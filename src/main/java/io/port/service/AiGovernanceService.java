package io.port.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import io.port.client.PortClient;
import io.port.client.model.CreateEntityRequest;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class AiGovernanceService {

    @RestClient
    PortClient portClient;

    public void createSampleAiGovernanceData() {
        Log.info("Creating sample AI governance data...");
        
        try {
            createSampleAiPolicies();
            createSampleAiApplications();
            createSampleUsageMetrics();
            createSampleRiskAssessments();
            Log.info("Sample AI governance data created successfully");
        } catch (Exception e) {
            Log.error("Failed to create sample AI governance data", e);
        }
    }

    private void createSampleAiPolicies() {
        List<Map<String, Object>> policies = List.of(
            Map.of(
                "identifier", "data_privacy_policy",
                "title", "Data Privacy Protection Policy",
                "properties", Map.of(
                    "description", "Ensures AI applications comply with data privacy regulations",
                    "policy_type", "data_privacy",
                    "severity", "critical",
                    "status", "active",
                    "applicable_categories", List.of("generative_ai", "nlp", "computer_vision"),
                    "implementation_guidance", "All AI applications must implement data anonymization and obtain user consent",
                    "created_date", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    "last_updated", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    "review_frequency_days", 90,
                    "next_review_date", LocalDateTime.now().plusDays(90).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                )
            ),
            Map.of(
                "identifier", "ethical_ai_policy",
                "title", "Ethical AI Development Policy",
                "properties", Map.of(
                    "description", "Ensures AI systems are developed and deployed ethically",
                    "policy_type", "ethical_ai",
                    "severity", "high",
                    "status", "active",
                    "applicable_categories", List.of("generative_ai", "ml_prediction", "recommendation"),
                    "implementation_guidance", "AI systems must be tested for bias and fairness before deployment",
                    "created_date", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    "last_updated", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    "review_frequency_days", 180,
                    "next_review_date", LocalDateTime.now().plusDays(180).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                )
            )
        );

        for (Map<String, Object> policy : policies) {
            createEntitySafely("ai_policy", policy);
        }
    }

    private void createSampleAiApplications() {
        List<Map<String, Object>> applications = List.of(
            Map.of(
                "identifier", "customer_chat_assistant",
                "title", "Customer Chat Assistant",
                "properties", Map.of(
                    "description", "AI-powered customer support chatbot using GPT-4",
                    "ai_category", "generative_ai",
                    "risk_level", "medium",
                    "data_sensitivity", "internal",
                    "compliance_status", "compliant",
                    "deployment_environment", "production",
                    "created_date", LocalDateTime.now().minusDays(30).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    "last_audit_date", LocalDateTime.now().minusDays(15).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    "monthly_cost", 2500.00,
                    "api_endpoint", "https://api.company.com/chat-assistant"
                )
            ),
            Map.of(
                "identifier", "document_analysis_ai",
                "title", "Document Analysis AI",
                "properties", Map.of(
                    "description", "AI system for automated document processing and analysis",
                    "ai_category", "nlp",
                    "risk_level", "high",
                    "data_sensitivity", "confidential",
                    "compliance_status", "pending_review",
                    "deployment_environment", "staging",
                    "created_date", LocalDateTime.now().minusDays(60).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    "last_audit_date", LocalDateTime.now().minusDays(45).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    "monthly_cost", 1800.00,
                    "api_endpoint", "https://staging.company.com/document-ai"
                )
            )
        );

        for (Map<String, Object> application : applications) {
            createEntitySafely("ai_application", application);
        }
    }

    private void createSampleUsageMetrics() {
        List<Map<String, Object>> metrics = List.of(
            Map.of(
                "identifier", "chat_assistant_tokens_daily",
                "title", "Chat Assistant Daily Token Usage",
                "properties", Map.of(
                    "metric_type", "token_usage",
                    "value", 150000.0,
                    "unit", "tokens",
                    "time_period", "daily",
                    "recorded_date", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    "threshold_warning", 200000.0,
                    "threshold_critical", 300000.0,
                    "status", "normal"
                ),
                "relations", Map.of(
                    "ai_application", "customer_chat_assistant"
                )
            ),
            Map.of(
                "identifier", "document_ai_cost_monthly",
                "title", "Document AI Monthly Cost",
                "properties", Map.of(
                    "metric_type", "cost",
                    "value", 1800.0,
                    "unit", "usd",
                    "time_period", "monthly",
                    "recorded_date", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    "threshold_warning", 2000.0,
                    "threshold_critical", 2500.0,
                    "status", "normal"
                ),
                "relations", Map.of(
                    "ai_application", "document_analysis_ai"
                )
            )
        );

        for (Map<String, Object> metric : metrics) {
            createEntitySafely("ai_usage_metric", metric);
        }
    }

    private void createSampleRiskAssessments() {
        Map<String, Object> riskAssessmentProperties = new HashMap<>();
        riskAssessmentProperties.put("assessment_type", "periodic");
        riskAssessmentProperties.put("overall_risk_score", 6.0);
        riskAssessmentProperties.put("data_privacy_score", 8.0);
        riskAssessmentProperties.put("security_score", 7.0);
        riskAssessmentProperties.put("ethical_score", 8.0);
        riskAssessmentProperties.put("bias_risk_score", 5.0);
        riskAssessmentProperties.put("explainability_score", 6.0);
        riskAssessmentProperties.put("assessment_date", LocalDateTime.now().minusDays(7).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        riskAssessmentProperties.put("assessor", "security@company.com");
        riskAssessmentProperties.put("next_assessment_date", LocalDateTime.now().plusDays(83).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        riskAssessmentProperties.put("findings", "Application shows good privacy controls but needs improvement in bias detection");
        riskAssessmentProperties.put("recommendations", "Implement bias monitoring dashboard and regular model retraining");
        riskAssessmentProperties.put("mitigation_actions", List.of("Deploy bias detection tools", "Schedule quarterly model audits", "Implement user feedback loop"));
        riskAssessmentProperties.put("status", "approved");
        
        Map<String, Object> riskAssessment = new HashMap<>();
        riskAssessment.put("identifier", "chat_assistant_risk_assessment");
        riskAssessment.put("title", "Customer Chat Assistant Risk Assessment");
        riskAssessment.put("properties", riskAssessmentProperties);
        riskAssessment.put("relations", Map.of("ai_application", "customer_chat_assistant"));
        
        List<Map<String, Object>> assessments = List.of(riskAssessment);

        for (Map<String, Object> assessment : assessments) {
            createEntitySafely("ai_risk_assessment", assessment);
        }
    }

    private void createEntitySafely(String blueprint, Map<String, Object> entityData) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> properties = (Map<String, Object>) entityData.get("properties");
            @SuppressWarnings("unchecked")
            Map<String, Object> relations = (Map<String, Object>) entityData.getOrDefault("relations", Map.of());
            
            CreateEntityRequest request = CreateEntityRequest.builder()
                .withIdentifier((String) entityData.get("identifier"))
                .withTitle((String) entityData.get("title"))
                .withProperties(properties)
                .withRelations(relations)
                .build();

            portClient.createEntity(blueprint, request);
            Log.debugf("Created sample entity: %s in blueprint: %s", entityData.get("identifier"), blueprint);
            
        } catch (WebApplicationException e) {
            if (e.getResponse().getStatus() == Response.Status.CONFLICT.getStatusCode()) {
                Log.debugf("Entity already exists: %s", entityData.get("identifier"));
            } else {
                Log.warnf("Failed to create sample entity %s: Status %d", 
                         entityData.get("identifier"), e.getResponse().getStatus());
            }
        } catch (Exception e) {
            Log.errorf(e, "Unexpected error creating sample entity: %s", entityData.get("identifier"));
        }
    }
} 