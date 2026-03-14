package com.example;

import io.temporal.api.workflow.v1.WorkflowExecutionInfo;
import io.temporal.api.workflowservice.v1.ListWorkflowExecutionsRequest;
import io.temporal.api.workflowservice.v1.ListWorkflowExecutionsResponse;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.client.WorkflowExecutionMetadata;
import io.temporal.envconfig.ClientConfigProfile;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Stream;

public class ListWorkflowExecutions {

    private static final Logger log = LoggerFactory.getLogger(ListWorkflowExecutions.class);

    public static void main(String[] args) throws Exception {
        // Load connection config from environment variables and/or a TOML config file.
        // export TEMPORAL_PROFILE=<your profile>
        ClientConfigProfile profile = ClientConfigProfile.load();
        WorkflowServiceStubsOptions serviceStubsOptions = profile.toWorkflowServiceStubsOptions();
        WorkflowClientOptions clientOptions = profile.toWorkflowClientOptions();
        WorkflowClient client = WorkflowClient.newInstance(
                WorkflowServiceStubs.newServiceStubs(serviceStubsOptions), clientOptions);

        String namespace = client.getOptions().getNamespace();
        log.info("\n\n[USING CLIENT]");
        log.info("Listing workflow executions for namespace: {}", namespace);

        // Pass null to list all executions, or a visibility query string to filter.
        // Example query: "WorkflowType = 'MyWorkflow' AND ExecutionStatus = 'Running'"
        Stream<WorkflowExecutionMetadata> executions = client.listExecutions(null);

        executions.forEach(meta -> {
            String workflowId = meta.getExecution().getWorkflowId();
            String runId      = meta.getExecution().getRunId();
            String type       = meta.getWorkflowType();
            String status     = meta.getStatus().name();
            log.info("workflowId={} runId={} type={} status={}", workflowId, runId, type, status);
        });

        log.info("\n\n[USING GRPC SERVICE STUB]");
        log.info("Listing workflow executions for namespace: {}", namespace);

        ListWorkflowExecutionsRequest listWorkflowExecutionRequest = 
            ListWorkflowExecutionsRequest.newBuilder().setNamespace(namespace).build();
        ListWorkflowExecutionsResponse listWorkflowExecutionsResponse =
            client
                .getWorkflowServiceStubs()
                .blockingStub()
                .listWorkflowExecutions(listWorkflowExecutionRequest);

        List<WorkflowExecutionInfo> executionList = listWorkflowExecutionsResponse.getExecutionsList();
        for (WorkflowExecutionInfo info : executionList) {
            log.info("workflowId={}", info.getExecution().getWorkflowId());
            String workflowId = info.getExecution().getWorkflowId();
            String runId      = info.getExecution().getRunId();
            String type       = info.getType().getName();
            String status     = info.getStatus().name();
            log.info("workflowId={} runId={} type={} status={}", workflowId, runId, type, status);

        }
    }
}
