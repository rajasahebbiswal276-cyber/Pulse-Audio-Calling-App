\# Pulse – Technical Notes



\## 1. Architecture



Pulse uses a React Native Expo frontend and a Java 21 Spring Boot backend.



SQLite is used for persistent application data.



The backend is responsible for:

\- OTP verification

\- Wallet balance management

\- Call creation and termination

\- Heartbeat processing

\- Billing calculations



The frontend displays the responses received from the backend.



\## 2. Important Design Decisions



\### Server-authoritative billing



The backend is the single source of truth for wallet balance and call charges. The frontend does not calculate or deduct charges independently.



\### Billing per started minute



The application charges ₹1 for every started minute.



The calculation uses:



`(elapsedSeconds + 59) / 60`



Examples:

\- 28 seconds = ₹1

\- 60 seconds = ₹1

\- 61 seconds = ₹2

\- 120 seconds = ₹2



\### Duplicate heartbeat protection



The backend stores the last billed minute for each call. Repeated heartbeats within the same billing minute do not create another charge.



\### Wallet reaches zero



When the wallet balance reaches zero, the backend marks the call as COMPLETED. Further heartbeats for that call are rejected.



\### Mock audio and OTP



OTP is simulated for development. Audio calling is also mocked; no real audio streaming provider or WebRTC is integrated.



\### Call start billing



No amount is deducted when the call starts. The first heartbeat or manual call termination processes the applicable started-minute charge.



\## 3. Testing



The following scenarios were manually verified:

\- Two heartbeats at 27 and 49 seconds resulted in only ₹1 total charge.

\- A 61-second call resulted in ₹2 total charges.

\- A call automatically completed when the wallet reached zero.

\- A heartbeat after call completion was rejected.

\- Manual call termination worked.



Backend automated tests completed successfully using:



`mvn clean test`



\## 4. AI Mistake Corrected Manually



During API testing, an incorrect call ID was used for a heartbeat request. The actual active call had a different ID.



I checked the active call response and corrected the request to use the actual call ID returned by the backend. This allowed the heartbeat test to proceed correctly.



\## 5. Current Limitations



\- No real audio streaming.

\- No real SMS OTP provider.

\- No real payment gateway.

\- Authentication uses mock OTP and does not implement production token-based authorization.
