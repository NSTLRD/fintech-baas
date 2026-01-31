package com.starenterprisesolutions.fintechplatform.advisor.handlers;

import com.starenterprisesolutions.fintechplatform.advisor.domain.Insight;
import com.starenterprisesolutions.fintechplatform.advisor.domain.InsightRepository;
import com.starenterprisesolutions.fintechplatform.advisor.queries.GetUserInsightsQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetUserInsightsQueryHandler {
    
    private final InsightRepository insightRepository;
    
    @Transactional(readOnly = true)
    public Page<Insight> handle(GetUserInsightsQuery query) {
        log.debug("Getting insights for user: {}", query.getUserId());
        
        PageRequest pageRequest = PageRequest.of(query.getPage(), query.getSize());
        
        // If specific filters are provided, use custom queries
        if (query.getSymbol() != null) {
            List<Insight> insights = insightRepository.findByUserIdAndSymbolAndIsArchivedOrderByGeneratedAtDesc(
                query.getUserId(), 
                query.getSymbol(), 
                !query.getIncludeArchived()
            );
            return Page.empty(); // Convert list to page if needed
        }
        
        if (query.getInsightType() != null) {
            try {
                Insight.InsightType type = Insight.InsightType.valueOf(query.getInsightType().toUpperCase());
                List<Insight> insights = insightRepository.findByUserIdAndInsightTypeAndIsArchivedOrderByGeneratedAtDesc(
                    query.getUserId(), 
                    type, 
                    !query.getIncludeArchived()
                );
                return Page.empty(); // Convert list to page if needed
            } catch (IllegalArgumentException e) {
                log.warn("Invalid insight type: {}", query.getInsightType());
            }
        }
        
        // Default: get all user insights with pagination
        return insightRepository.findByUserIdAndIsArchivedOrderByGeneratedAtDesc(
            query.getUserId(), 
            !query.getIncludeArchived(), 
            pageRequest
        );
    }
}