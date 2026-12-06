\# Pulse – Paid Audio Call Application



\## Project Overview



Pulse is a small paid audio-call application with mock audio functionality. Users can log in using mock OTP, top up their wallet, and call a seeded listener named Asha.



The backend is the source of truth for wallet balance and call billing. Actual audio streaming and third-party audio services are not implemented.



\## Technology Stack



\### Backend

\- Java 21

\- Spring Boot

\- Spring Data JPA

\- SQLite

\- Maven



\### Mobile / Frontend

\- React Native

\- Expo

\- TypeScript



\## Project Structure



\- `pulse-backend/` – Spring Boot backend

\- `pulse-mobile/` – Expo frontend



\## Prerequisites



\- Java 21

\- Maven

\- Node.js and npm

\- Expo CLI through npx



\## Running the Backend



1\. Open `pulse-backend` in Spring Tool Suite.

2\. Run the Spring Boot application.

3\. Backend URL: `http://localhost:8080`



The application seeds a test caller and listener on startup.



\## Test Account



\- Phone number: `+910000000001`

\- Listener: Asha

\- Initial wallet balance: ₹0



\## Mock OTP Login



Request OTP:



`POST /api/auth/send-otp`



Request body:



```json

{

&#x20; "phone": "+910000000001"

}

```



The development API response includes the mock OTP.



Verify OTP:



`POST /api/auth/verify-otp`



Request body:



```json

{

&#x20; "phone": "+910000000001",

&#x20; "otp": "YOUR\_MOCK\_OTP"

}

```



\## Wallet



Top up wallet:



`POST /api/wallet/top-up`



Request body:



```json

{

&#x20; "userId": 1,

&#x20; "amount": 5

}

```



\## Calls



Start call:



`POST /api/calls/start`



Request body:



```json

{

&#x20; "userId": 1,

&#x20; "listenerId": 1

}

```



Heartbeat:



`POST /api/calls/heartbeat`



Request body:



```json

{

&#x20; "callId": 1

}

```



End call:



`POST /api/calls/{callId}/end`



\## Billing Rules



\- ₹1 is charged per started minute.

\- A 61-second call costs ₹2.

\- Repeated heartbeats within the same started minute do not cause duplicate charges.

\- The server calculates charges and updates the wallet.

\- The call automatically completes when the wallet balance reaches ₹0.



\## Running the Mobile Application



1\. Open a terminal in `pulse-mobile`.

2\. Install dependencies:



&#x20;  `npm install`



3\. Start Expo for web:



&#x20;  `npx expo start --web --port 8083 --clear`



4\. Open `http://localhost:8083`.



The backend must be running on port 8080.



\## Running Backend Tests



From the `pulse-backend` directory:



`mvn clean test`



\## Verified Scenarios



\- Mock OTP login

\- Wallet top-up

\- Start call

\- Heartbeat billing

\- Duplicate heartbeat within the same started minute

\- 61-second billing

\- Manual call termination

\- Automatic termination at zero balance

\- Rejection of heartbeat after call completion



\## Limitations



\- Audio is mocked; no real audio streaming or WebRTC is implemented.

\- OTP delivery is mocked; no SMS provider is integrated.

\- Wallet top-up is simulated; no real payment gateway is integrated.
