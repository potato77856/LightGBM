package com.appliance.recommend.service;

import com.appliance.recommend.dto.RecommendationRequest;
import com.appliance.recommend.dto.UserBehaviorDTO;
import com.appliance.recommend.entity.Product;
import com.appliance.recommend.vo.RecommendationItemVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class RecommendationService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${recommendation.service.url:http://localhost:5000}")
    private String recommendationServiceUrl;

    public List<RecommendationItemVO> getRecommendations(Long userId, Double userLat, Double userLng, Integer topK, Boolean refresh) {
        List<UserBehaviorDTO> behaviors = userBehaviorService.getUserBehaviors(userId, 50);

        RecommendationRequest request = new RecommendationRequest();
        request.setUserId(userId);
        request.setUserLatitude(userLat);
        request.setUserLongitude(userLng);
        request.setTopK(topK != null ? topK : 10);
        request.setUserBehaviors(behaviors);
        request.setRefresh(refresh != null ? refresh : false);

        try {
            return callPythonRecommendationService(request);
        } catch (ResourceAccessException e) {
            log.warn("Python recommendation service unavailable, using fallback strategy: {}", e.getMessage());
            return getFallbackRecommendations(topK != null ? topK : 10);
        } catch (Exception e) {
            log.error("Failed to call recommendation service: {}", e.getMessage(), e);
            return getFallbackRecommendations(topK != null ? topK : 10);
        }
    }

    private List<RecommendationItemVO> callPythonRecommendationService(RecommendationRequest request) {
        String url = recommendationServiceUrl + "/api/recommend";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<RecommendationRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            try {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode recommendationsNode = root.get("recommendations");

                if (recommendationsNode != null && recommendationsNode.isArray()) {
                    return objectMapper.readValue(
                            recommendationsNode.toString(),
                            new TypeReference<List<RecommendationItemVO>>() {}
                    );
                }
            } catch (Exception e) {
                log.error("Failed to parse recommendation response: {}", e.getMessage());
            }
        }

        return getFallbackRecommendations(request.getTopK());
    }

    private List<RecommendationItemVO> getFallbackRecommendations(int topK) {
        List<Product> hotProducts = productService.getHotProducts(topK);
        List<RecommendationItemVO> fallback = new ArrayList<>();

        for (int i = 0; i < hotProducts.size(); i++) {
            Product product = hotProducts.get(i);
            RecommendationItemVO item = new RecommendationItemVO();
            item.setProductId(product.getId());
            item.setRank(i + 1);
            item.setScore(0.9 - i * 0.05);
            item.setReason("热门商品推荐");
            fallback.add(item);
        }

        log.info("Using fallback recommendation strategy, returning {} hot products", fallback.size());
        return fallback;
    }
}
