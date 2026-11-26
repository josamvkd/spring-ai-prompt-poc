# Spring AI Prompt POC

A Proof of Concept (POC) exploring AI Prompt Engineering using **Spring Boot, Spring AI, and OpenAI**. This project demonstrates AI Prompt Templates, Prompt Stuffing, externalized prompt management, dynamic parameter injection, and context-driven AI-generated responses through an airline booking assistant use case.

## Overview

Prompt engineering plays an important role in building reliable AI-powered applications. Instead of hardcoding instructions and user inputs directly into Java code, Spring AI allows developers to externalize prompts into template files and dynamically inject application data at runtime.

This POC demonstrates how to build an AI-powered airline booking assistant using Spring AI's `ChatClient` and external prompt templates.

## Key Features

- Integration of OpenAI with Spring Boot using Spring AI.
- AI Prompt Templates using external `.st` files.
- Separation of System and User prompt templates.
- Dynamic prompt parameter injection using `.param()`.
- Prompt Stuffing to provide customer and booking context to the AI model.
- Externalized AI instructions and business policies.
- Reusable prompt templates.
- Multiple System prompt configurations for different booking-assistance scenarios.
- AI-generated responses using Spring AI `ChatClient`.

## Technology Stack

- Java
- Spring Boot
- Spring AI
- OpenAI API
- Maven
- REST / Spring AI ChatClient
- StringTemplate (`.st`) prompt resources

## Project Use Case: Airline Booking AI Assistant

This POC uses an airline booking assistant scenario.

The assistant receives customer and booking information and generates a response based on predefined system instructions and customer input.

### Input Parameters

| Parameter | Description |
|---|---|
| `customerName` | Name of the customer requesting assistance. |
| `orderId` | Airline booking or order reference. |
| `customerMessage` | Customer's question or booking-related request. |

### Example Input

```text
Customer Name: John
Order ID: ORD123456
Customer Message: I want to know the status of my flight booking.
```

The application injects these values into the User prompt template before sending the request to the OpenAI model.

## Prompt Template Structure

The implementation uses external prompt files stored under:

```text
src/main/resources/
└── prompts/
    ├── airline_booking_system_template.st
    ├── airline_booking_user_template.st
    └── airline_booking_system_policy.st
```

### 1. System Prompt Template

File: `airline_booking_system_template.st`

The System prompt defines the AI assistant's role, behaviour, responsibilities, and response guidelines.

It can contain instructions such as:

```text
You are an airline booking assistant.

Help customers with airline booking-related questions.
Provide clear and concise responses.
Use the booking information supplied in the user message.
Do not invent booking details or claim to have performed
actions that were not actually completed.
```

*The above is an illustrative template. The actual instructions should match the contents of your repository's `.st` file.*

### 2. User Prompt Template

File: `airline_booking_user_template.st`

The User prompt template contains placeholders for dynamically supplied customer and booking information.

Illustrative example:

```text
Customer Details:
Customer Name: {customerName}
Order ID: {orderId}

Customer Message:
{customerMessage}

Please assist the customer with the above request.
```

The application replaces the placeholders with actual values at runtime.

### 3. System Policy Template

File: `airline_booking_system_policy.st`

This file contains an alternative System prompt for applying a different set of instructions or business policies to the airline booking assistant.

It allows the application to switch System-level instructions without changing the Java service implementation.

*The exact policy behaviour depends on the instructions defined in this template file.*

## Implementation: AirlineBookingAIAssistantService

The `AirlineBookingAIAssistantService` class demonstrates two approaches to using external System and User prompt templates.

### 1. Loading External Prompt Templates

Spring's `@Value` annotation injects the prompt resources from the classpath.

```java
@Value("classpath:prompts/airline_booking_system_template.st")
private Resource airlineBookingSystemPrompt;

@Value("classpath:prompts/airline_booking_user_template.st")
private Resource airlineBookingUserPrompt;
```

The alternative System policy template is loaded separately:

```java
@Value("classpath:prompts/airline_booking_system_policy.st")
private Resource airlineBookingSystemPolicy;
```

**Key concepts:**
- Externalizing prompts from Java source code.
- Loading prompt files using Spring's `Resource` abstraction.
- Maintaining separate System and User prompt templates.
- Supporting reusable and maintainable prompt definitions.

### 2. AI Prompt Templates with Dynamic Parameters

Method: `assistWithBooking()`

```java
public String assistWithBooking(
        String customerName,
        String orderId,
        String customerMessage) {

    return chatClient
            .prompt()
            .system(airlineBookingSystemPrompt)
            .user(promptUserSpec -> promptUserSpec
                    .text(airlineBookingUserPrompt)
                    .param("customerName", customerName)
                    .param("orderId", orderId)
                    .param("customerMessage", customerMessage))
            .call()
            .content();
}
```

**How it works:**

1. `.prompt()` starts building a new prompt.
2. `.system(airlineBookingSystemPrompt)` loads the System instructions from the external template.
3. `.text(airlineBookingUserPrompt)` loads the User prompt template.
4. `.param()` injects the corresponding runtime values into the template placeholders.
5. `.call()` sends the completed prompt to the configured AI model.
6. `.content()` retrieves the generated response as a `String`.

This approach demonstrates how dynamic customer and booking information can be supplied to an AI model without hardcoding the prompt content in Java.

### 3. Prompt Stuffing with an Alternative System Policy

Method: `bookingAIAssistance()`

```java
public String bookingAIAssistance(
        String customerName,
        String orderId,
        String customerMessage) {

    return chatClient
            .prompt()
            .system(airlineBookingSystemPolicy)
            .user(promptUserSpec -> promptUserSpec
                    .text(airlineBookingUserPrompt)
                    .param("customerName", customerName)
                    .param("orderId", orderId)
                    .param("customerMessage", customerMessage))
            .call()
            .content();
}
```

This method follows the same prompt construction approach as `assistWithBooking()`, but uses a different System prompt resource.

**Key concepts:**
- Reusing the same User prompt template.
- Applying an alternative System policy.
- Supplying customer and booking context dynamically.
- Separating business instructions from application logic.

## Understanding Prompt Templates vs Prompt Stuffing

### AI Prompt Templates

Prompt templates allow developers to define reusable instructions and placeholders in external files.

For example:

```text
Customer Name: {customerName}
Order ID: {orderId}
Customer Message: {customerMessage}
```

At runtime, Spring AI replaces these placeholders with the values supplied through `.param()`.

### Prompt Stuffing

Prompt Stuffing is the practice of including relevant contextual information directly in a prompt so the AI model can use it when generating a response.

In this POC, the following information is supplied as context:

- Customer name.
- Airline booking order ID.
- Customer message.
- System instructions and applicable booking policies.

The model receives this context as part of the completed prompt.

**Important distinction:** Prompt templates define the reusable structure of a prompt. Prompt stuffing describes the inclusion of relevant context in that prompt. They can be used together, as demonstrated in this project.

## Method Comparison

| Method | System Prompt | User Prompt | Main Purpose |
|---|---|---|---|
| `assistWithBooking()` | `airline_booking_system_template.st` | `airline_booking_user_template.st` | Standard airline booking assistance. |
| `bookingAIAssistance()` | `airline_booking_system_policy.st` | `airline_booking_user_template.st` | Airline booking assistance using alternative System instructions. |

## Configuration

### 1. Configure OpenAI API Key

Set your OpenAI API key as an environment variable:

```bash
export OPENAI_API_KEY=your-openai-api-key
```

### 2. Configure application.yml

Add the following configuration to `src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: spring-ai-prompt-poc
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
```

Ensure that the Spring AI OpenAI starter dependency is included in your Maven `pom.xml`, using a version compatible with your Spring Boot and Spring AI setup.

## Getting Started

### Clone the Repository

```bash
git clone <repository-url>
```

### Navigate to the Project

```bash
cd spring-ai-prompt-poc
```

### Run the Application

Using Maven:

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

Ensure the OpenAI API key is configured before starting the application.

## Best Practices

- Keep System and User prompts in separate template files.
- Use meaningful parameter names in prompt templates.
- Avoid hardcoding business instructions in Java service classes.
- Maintain version control for prompt templates.
- Validate and sanitize user-provided input before adding it to prompts.
- Avoid including unnecessary customer or booking information.
- Do not treat System instructions as a security boundary.
- Verify booking information and execute actual booking operations through trusted backend services rather than relying on AI-generated claims.
- Monitor token consumption and manage prompt length to control cost and latency.

## Learning Objectives

This POC helps understand:

- How Spring AI integrates with OpenAI.
- How to create and manage external AI prompt templates.
- How to load prompt files using Spring's `Resource`.
- How to inject dynamic values using `.param()`.
- How to implement Prompt Stuffing.
- How to separate System instructions from User input.
- How to reuse User prompt templates with different System policies.
- How to generate AI responses using Spring AI `ChatClient`.

## References

- [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
- [Spring AI ChatClient Documentation](https://docs.spring.io/spring-ai/reference/api/chatclient.html)
- [OpenAI API Documentation](https://platform.openai.com/docs/)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/index.html)

---

**Note:** This repository is a learning-oriented Proof of Concept exploring AI Prompt Engineering techniques using Spring Boot, Spring AI, and OpenAI.
