# AWS Java Projects

This repository contains a small set of Java projects used to experiment with Spring Boot applications and AWS infrastructure.

## Repository layout

| Path | Description |
| --- | --- |
| `aws_project01` | Spring Boot REST API for product CRUD operations. It stores products in MariaDB and publishes product lifecycle events to Amazon SNS. |
| `aws_project02` | Minimal Spring Boot scaffold. It currently contains only the generated application entry point and default test. |
| `aws_cdk` | AWS CDK Java application that provisions the infrastructure for `aws_project01`. |

## Technology stack

- Java 17
- Spring Boot 3.x
- Gradle wrapper for the Spring Boot projects
- Maven for the CDK project
- AWS CDK v2
- MariaDB/MySQL-compatible database
- Amazon SNS
- Docker, for packaging `aws_project01`

## `aws_project01`

`aws_project01` is the main application in this repository. It exposes product endpoints, persists product data with Spring Data JPA, and publishes SNS events when products are created, updated, or deleted.

### Runtime configuration

Default configuration is in `aws_project01/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mariadb://localhost:3306/aws_project01
spring.datasource.username=root
spring.datasource.password=root
aws.region=us-east-1
aws.sns.topic.product.events.arn=product-events
```

For the normal profile, the app uses the AWS default credentials provider chain. For the `local` profile, it points SNS to LocalStack at `http://localhost:4566`.

### Run locally

Start MariaDB with a database named `aws_project01`, then run:

```powershell
cd aws_project01
.\gradlew.bat bootRun
```

To run with the local SNS configuration, start LocalStack and use the `local` Spring profile:

```powershell
cd aws_project01
.\gradlew.bat bootRun --args='--spring.profiles.active=local'
```

### Run tests

```powershell
cd aws_project01
.\gradlew.bat test
```

### Build the application

```powershell
cd aws_project01
.\gradlew.bat clean build
```

### Build the Docker image

The Gradle build uses the Palantir Docker plugin. The image name is based on the project group and name:

```powershell
cd aws_project01
.\gradlew.bat docker
```

Current image configuration:

- Group: `wfortini21`
- Project name: `aws_project01`
- Version: `5.0.0`
- Runtime image: `eclipse-temurin:17-jdk-alpine`

The CDK service stack currently deploys `wfortini21/aws_project01:5.0.0`.

### API endpoints

Base path: `/api/products`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/products` | List all products. |
| `POST` | `/api/products` | Create a product and publish a `PRODUCT_CREATED` event. |
| `PUT` | `/api/products/{id}` | Update a product and publish a `PRODUCT_UPDATE` event. |
| `DELETE` | `/api/products/{id}` | Delete a product and publish a `PRODUCT_DELETED` event. |
| `GET` | `/api/products/bycode?code={code}` | Find one product by its unique code. |
| `GET` | `/api/test/get/{name}` | Simple test endpoint. |
| `GET` | `/api/test/dog/{name}` | Simple test endpoint. |

Example product payload:

```json
{
  "name": "Keyboard",
  "model": "K100",
  "code": "KB001",
  "price": 199.9
}
```

## `aws_project02`

`aws_project02` is a basic Spring Boot project scaffold.

Run it locally:

```powershell
cd aws_project02
.\gradlew.bat bootRun
```

Run tests:

```powershell
cd aws_project02
.\gradlew.bat test
```

## `aws_cdk`

`aws_cdk` defines the AWS infrastructure for `aws_project01`.

### Stacks

| Stack | Purpose |
| --- | --- |
| `Vpc` | Creates a VPC with two Availability Zones and no NAT gateways. |
| `Cluster` | Creates an ECS cluster named `cluster-01`. |
| `Sns` | Creates an SNS topic named `product-events` and adds an email subscription. |
| `Rds` | Creates a MySQL 5.7 RDS instance named `aws-project01-db`. |
| `Service01` | Deploys `aws_project01` as an ECS Fargate service behind an Application Load Balancer on port `8080`. |

### CDK commands

```powershell
cd aws_cdk
mvn package
cdk ls
cdk synth
cdk diff
cdk deploy --parameters Rds:databasePassword=<password>
```

The CDK app is configured in `cdk.json` to run through Maven:

```json
{
  "app": "mvn -e -q compile exec:java"
}
```

### Deployment notes

- The RDS password is passed as a CloudFormation parameter named `databasePassword`.
- The RDS endpoint and password are exported by the `Rds` stack and imported by `Service01`.
- `Service01` configures the Spring datasource and SNS topic ARN through environment variables.
- The Fargate service uses `/actuator/health` as its load balancer health check.
- The VPC and RDS settings are suitable for experimentation; the code comments explicitly note that public subnets and zero NAT gateways are not production settings.

## Generated files

The repository currently contains generated build output such as:

- `aws_project01/build`
- `aws_project01/.gradle`
- `aws_cdk/target`
- `aws_cdk/cdk.out`

These directories are build artifacts and can be regenerated from source.
