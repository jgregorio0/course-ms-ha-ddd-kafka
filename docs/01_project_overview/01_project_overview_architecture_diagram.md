# Architecture diagram

## Components

```mermaid
graph LR
%% Subgrafo HTTP Client
    subgraph HTTP_Client["HTTP Client / Postman"]
        Client["Postman"]
    end

%% Subgrafo Customer Service
    subgraph Customer_Service["Customer Service"]
        CS_Core["Materialized View<br/>CQRS & Messaging"]
        CS_DB[("Local database")]
        CS_Core --> CS_DB
    end

%% Subgrafo Order Service (SAGA Coordinator)
    subgraph Order_Service["Order Service (SAGA Coordinator)"]
        OS_BL["Business Logic"]
        OS_API["REST API"]
        OS_MSG["Messaging"]
        OS_DA["Data Access"]
        OS_DB[("Local database")]
        OS_DA -->|" 1, 7, 13 "| OS_DB
    end

%% Subgrafo KAFKA
    subgraph KAFKA["KAFKA"]
        T_PRQ["payment-request-topic"]
        T_PRS["payment-response-topic"]
        T_RRQ["restaurant-approval-request-topic"]
        T_RRS["restaurant-approval-response-topic"]
    end

%% Subgrafo Payment Service
    subgraph Payment_Service["Payment Service"]
        PS_BL["Business Logic"]
        PS_MSG["Messaging"]
        PS_DA["Data Access"]
        PS_DB[("Local database")]
        PS_DA -->|" 4 "| PS_DB
    end

%% Subgrafo Restaurant Service
    subgraph Restaurant_Service["Restaurant Service"]
        RS_BL["Business Logic"]
        RS_MSG["Messaging"]
        RS_DA["Data Access"]
        RS_DB[("Local database")]
        RS_DA -->|" 10 "| RS_DB
    end

%% Interacciones HTTP & Customer
    Client -->|" HTTP POST<br/>Order Food Json Request "| Order_Service
    Client -->|" HTTP GET<br/>Query Order Status "| Order_Service
    Customer_Service -->|" provides customer data "| Order_Service
%% Flujos del SAGA via Kafka
    Order_Service -->|" 2 "| T_PRQ
    T_PRQ -->|" 3 "| Payment_Service
    Payment_Service -->|" 5 "| T_PRS
    T_PRS -->|" 6 "| Order_Service
    Order_Service -->|" 8 "| T_RRQ
    T_RRQ -->|" 9 "| Restaurant_Service
    Restaurant_Service -->|" 11 "| T_RRS
    T_RRS -->|" 12 "| Order_Service

```

* **HTTP Client / Postman:** The external interface initiating client interactions (placing orders and polling order
  status via REST).
* **Order Service (SAGA Coordinator):** The central orchestrator responsible for managing the order lifecycle.
    * **Layers:** REST API (controllers), Business Logic (SAGA orchestrator), Messaging (Kafka producers/consumers),
      Data Access (repository layer).
    * **Database:** Isolated local database storing state transitions.
* **Customer Service:** Maintains customer profiles and utilizes **CQRS & Materialized Views** to provide fast,
  decoupled read data to the Order Service.
* **Apache Kafka Message Broker:** Handles asynchronous event delivery across four dedicated topics:
    * `payment-request-topic` & `payment-response-topic`
    * `restaurant-approval-request-topic` & `restaurant-approval-response-topic`
* **Payment Service:** Encapsulates payment domain logic, listens for payment commands, and maintains its own
  transactional database state.
* **Restaurant Service:** Encapsulates restaurant availability and order approval logic, maintaining its own database
  state.

## Execution Flow

### Phase 1: Order Creation

* **Client Request:** The HTTP Client sends an `HTTP POST` request with order details to the **Order Service**.
* **Step 1:** The **Order Service** validates the request, fetches necessary customer information from the **Customer
  Service**, and persists the initial order state (`PENDING`) into its local database.

### Phase 2: Payment Processing SAGA

* **Step 2:** **Order Service** publishes a `PaymentRequestEvent` to the `payment-request-topic`.
* **Step 3:** **Payment Service** consumes the event from `payment-request-topic`.
* **Step 4:** **Payment Service** processes the transaction (e.g., charging card/credits) and updates its local
  database.
* **Step 5:** **Payment Service** publishes a `PaymentResponseEvent` to `payment-response-topic`.
* **Step 6:** **Order Service** consumes the payment response from `payment-response-topic`.
* **Step 7:** **Order Service** updates the order status in its local database based on the payment result (e.g.,
  `PAID`).

### Phase 3: Restaurant Approval SAGA

* **Step 8:** **Order Service** publishes an `ApprovalRequestEvent` to `restaurant-approval-request-topic`.
* **Step 9:** **Restaurant Service** consumes the event from `restaurant-approval-request-topic`.
* **Step 10:** **Restaurant Service** verifies item availability with the restaurant and persists the status in its
  local database.
* **Step 11:** **Restaurant Service** emits an `ApprovalResponseEvent` to `restaurant-approval-response-topic`.
* **Step 12:** **Order Service** consumes the approval result from `restaurant-approval-response-topic`.
* **Step 13:** **Order Service** performs the final state update in its local database (e.g., `APPROVED` or
  `CANCELLED`).

### Phase 4: Order Status Polling

* **Client Query:** The client continuously or periodically queries the **Order Service** via `HTTP GET` to retrieve
  real-time order status updates.

## State diagram

```mermaid
stateDiagram-v2
    [*] --> PENDING
    PENDING --> PAID
    PENDING --> CANCELLED
    PAID --> APPROVED
    PAID --> CANCELLING
    CANCELLING --> CANCELLED
    APPROVED --> [*]
    CANCELLED --> [*]
```

# Sequence diagram

```mermaid
sequenceDiagram
autonumber
actor Client
participant OS as Order Service
participant CS as Customer Service
participant PRT as payment-request-topic
participant PS as Payment Service
participant PRST as payment-response-topic
participant ART as restaurant-approval-request-topic
participant RS as Restaurant Service
participant ARST as restaurant-approval-response-topic

    %% Phase 1: Order Creation
    rect rgb(55, 55, 55)
    note over Client, CS: Phase 1: Order Creation
    Client->>OS: HTTP POST /orders (Order Details)
    OS->>CS: Fetch Customer Info
    CS-->>OS: Return Customer Info
    OS->>OS: Persist Order State (PENDING)
    end

    %% Phase 2: Payment Processing SAGA
    rect rgb(66, 66, 66)
    note over OS, PRST: Phase 2: Payment Processing SAGA
    OS->>PRT: Publish PaymentRequestEvent
    PRT->>PS: Consume PaymentRequestEvent
    PS->>PS: Process Transaction & Update DB
    PS->>PRST: Publish PaymentResponseEvent
    PRST->>OS: Consume PaymentResponseEvent
    OS->>OS: Update Order Status (PAID / CANCELLED)
    end

    %% Phase 3: Restaurant Approval SAGA
    rect rgb(77, 77, 77)
    note over OS, ARST: Phase 3: Restaurant Approval SAGA
    OS->>ART: Publish ApprovalRequestEvent
    ART->>RS: Consume ApprovalRequestEvent
    RS->>RS: Verify Item Availability & Update DB
    RS->>ARST: Emit ApprovalResponseEvent
    ARST->>OS: Consume ApprovalResponseEvent
    OS->>OS: Final State Update (APPROVED / CANCELLED)
    end

    %% Phase 4: Order Status Polling
    rect rgb(88, 88, 88)
    note over Client, OS: Phase 4: Order Status Polling
    loop Periodically / Continuously
        Client->>OS: HTTP GET /orders/{id}/status
        OS-->>Client: Return Current Order Status
    end
    end
```