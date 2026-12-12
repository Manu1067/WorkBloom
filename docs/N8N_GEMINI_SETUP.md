# WorkBloom – n8n + Google Gemini API Setup

## 1. Overview

WorkBloom uses **n8n** as an automation layer and the **Google Gemini API** as its AI provider to generate personalized employee wellness recommendations.

The integration processes employee mood information, generates AI-powered wellness suggestions, and returns structured responses to the Spring Boot backend.

## 2. System Architecture

```text
React Frontend
      |
      | Employee mood / wellness request
      v
Spring Boot Backend
(AiWellnessServiceImpl)
      |
      | HTTP POST request
      v
n8n Workflow
      |
      | Prompt processing
      v
Google Gemini API
      |
      | AI-generated response
      v
n8n Workflow
      |
      | Response formatting
      v
Spring Boot Backend
      |
      | AiWellnessResponse
      v
React Frontend
```

## 3. Technology Stack

| Component | Technology |
|---|---|
| Frontend | React.js |
| Backend | Java, Spring Boot |
| Automation | n8n |
| AI Provider | Google Gemini API |
| Communication | REST API / HTTP Webhook |
| Database | PostgreSQL |

## 4. Prerequisites

Before configuring the integration, ensure you have:

- Docker Desktop installed and running.
- WorkBloom backend configured.
- n8n service available through Docker Compose.
- A Google Gemini API key.
- Access to the WorkBloom n8n workflow.

## 5. Starting n8n

Start the n8n service from the WorkBloom project root:

```powershell
docker compose up -d n8n
```

Check whether the container is running:

```powershell
docker compose ps
```

View n8n logs:

```powershell
docker compose logs -f n8n
```

Open the n8n interface using the locally configured n8n URL.

## 6. Google Gemini API Configuration

1. Obtain an API key from Google AI Studio.
2. Open the n8n interface.
3. Navigate to Credentials.
4. Create the appropriate Google Gemini API credential.
5. Enter the API key.
6. Save the credential.
7. Select this credential in the Gemini node used by the WorkBloom workflow.

**Security:** Never hardcode the Gemini API key in frontend code, workflow exports, or publicly accessible GitHub files. Store credentials securely in n8n.

## 7. Workflow Configuration

The WorkBloom wellness workflow should perform the following operations:

1. Receive employee wellness information through the configured n8n webhook.
2. Extract relevant information such as employee ID, mood, and other supported context.
3. Construct an appropriate wellness prompt.
4. Send the prompt to the Google Gemini API.
5. Receive the generated AI response.
6. Format the response into the structure expected by the Spring Boot backend.
7. Return the response through the webhook.

Ensure the workflow is activated and its webhook configuration matches the URL used by Spring Boot.

## 8. Backend Integration

The Spring Boot backend communicates with n8n through the wellness service implementation.

Relevant component:

`AiWellnessServiceImpl`

The backend is responsible for:

- Sending employee wellness information to n8n.
- Handling the n8n response.
- Mapping the response to the `AiWellnessResponse` structure.
- Handling workflow failures and API errors.
- Returning the result to the React frontend.

Keep the n8n webhook URL and related configuration in environment variables rather than hardcoding deployment-specific URLs.

## 9. Response Handling

The n8n workflow must return valid JSON compatible with the response structure expected by Spring Boot.

Verify that:

- The webhook returns the expected HTTP status.
- The response contains all required fields.
- The backend can deserialize the response.
- Errors from Gemini or n8n are handled gracefully.

## 10. Troubleshooting

| Issue | Suggested Check |
|---|---|
| n8n is unavailable | Check Docker container status and logs. |
| Gemini authentication failure | Verify the configured API credential. |
| Webhook not responding | Check webhook URL, workflow activation, and HTTP method. |
| Invalid response | Verify the JSON structure returned by the workflow. |
| Backend connection failure | Check the configured n8n URL and network connectivity. |
| Gemini API errors | Check API availability, quota, and request configuration. |

## 11. Important Notes

- The current AI integration uses Google Gemini through n8n.
- Ollama is not required for this implementation.
- Keep API credentials outside source control.
- Local and production webhook URLs may differ.
- Ensure the n8n workflow is available before testing AI wellness features.
- For production deployment, use a securely hosted n8n instance with persistent storage and HTTPS.

---

**WorkBloom – AI-Powered Employee Wellness Platform**