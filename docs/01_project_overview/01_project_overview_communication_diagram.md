# Communication Diagram

```mermaid
flowchart TB
    subgraph OS_BOX["Order Service"]
        OS["SAGA Coordinator"]
        DB_OS[("Order DB\n(ACID)")]
        OS --> DB_OS
    end

    subgraph KAFKA["KAFKA"]
        PR_REQ["payment-request-topic"]
        PR_RES["payment-response-topic"]
        RA_REQ["restaurant-approval-request-topic"]
        RA_RES["restaurant-approval-response-topic"]
    end

    subgraph PS_BOX["Payment Service"]
        PS["Payment Service"]
        DB_PS[("Payment DB\n(ACID)")]
        PS --> DB_PS
    end

    subgraph RS_BOX["Restaurant Service"]
        RS["Restaurant Service"]
        DB_RS[("Restaurant DB\n(ACID)")]
        RS --> DB_RS
    end

%% Order Service to Kafka (Requests)
    OS -- " PENDING / CANCELLING " --> PR_REQ
    OS -- " PAID " --> RA_REQ
%% Kafka to Services
    PR_REQ --> PS
    RA_REQ --> RS
%% Services to Kafka (Responses)
    PS --> PR_RES
    RS --> RA_RES
%% Kafka to Order Service
    PR_RES -- " PAID / CANCELLED " --> OS
    RA_RES -- " APPROVED / CANCELLING " --> OS
```
