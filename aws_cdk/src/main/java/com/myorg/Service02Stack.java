package com.myorg;

import software.amazon.awscdk.*;
import software.amazon.awscdk.services.applicationautoscaling.EnableScalingProps;
import software.amazon.awscdk.services.ecs.*;
import software.amazon.awscdk.services.ecs.patterns.ApplicationLoadBalancedFargateService;
import software.amazon.awscdk.services.ecs.patterns.ApplicationLoadBalancedTaskImageOptions;
import software.amazon.awscdk.services.elasticloadbalancingv2.HealthCheck;
import software.amazon.awscdk.services.events.targets.SnsTopic;
import software.amazon.awscdk.services.logs.LogGroup;
import software.constructs.Construct;

import java.util.HashMap;
import java.util.Map;

public class Service02Stack extends Stack {
    public Service02Stack(final Construct scope, final String id, Cluster cluster) {

        this(scope, id, null, cluster);
    }

    public Service02Stack(final Construct scope, final String id, final StackProps props, Cluster cluster) {
        super(scope, id, props);

        Map<String, String> envVariables = new HashMap<>();
        // variables da stack do RDS
        envVariables.put("AWS_REGION", "us-east-1");
        //envVariables.put("AWS_SNS_TOPIC_PRODUCT_EVENTS_ARN", productEventTopic.getTopic().getTopicArn());

        LogDriver logDriver = LogDriver.awsLogs(AwsLogDriverProps.builder()
                .logGroup(LogGroup.Builder.create(this, "Service02LogGroup")
                        .logGroupName("Service02")
                        .removalPolicy(RemovalPolicy.DESTROY)
                        .build())
                .streamPrefix("Service02")
                .build());

        ApplicationLoadBalancedTaskImageOptions task = ApplicationLoadBalancedTaskImageOptions.builder()
                .containerName("aws_project02")
                .image(ContainerImage.fromRegistry("wfortini21/aws_project02:5.0.0"))
                .containerPort(9090)
                .logDriver(logDriver)
                .environment(envVariables)
                .build();


        ApplicationLoadBalancedFargateService service01 = ApplicationLoadBalancedFargateService
                .Builder.create(this, "ALB02")
                .serviceName("service-02")
                .cluster(cluster)
                .cpu(512)
                .memoryLimitMiB((1024))
                .desiredCount(2)
                .listenerPort(9090)
                .assignPublicIp(true) // when VPC have property  .natGateways(0)
                .taskImageOptions(task)
                .publicLoadBalancer(true)
                .build();

        service01.getTargetGroup().configureHealthCheck(HealthCheck.builder()
                .path("/actuator/health")
                .port("9090")
                .healthyHttpCodes("200")
                .build());

        ScalableTaskCount scalableTaskCount = service01.getService().autoScaleTaskCount(EnableScalingProps.builder()
                .minCapacity(2)
                .maxCapacity(4)
                .build());

        scalableTaskCount.scaleOnCpuUtilization("Service02AutoScaling", CpuUtilizationScalingProps.builder()
                .targetUtilizationPercent(50)
                .scaleInCooldown(Duration.seconds(60))
                .scaleOutCooldown(Duration.seconds(60))
                .build());

    }
}
