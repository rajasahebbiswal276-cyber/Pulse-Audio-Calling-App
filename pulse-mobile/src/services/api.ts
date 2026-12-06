
const API_BASE_URL = 'http://localhost:8080';

export interface AuthResponse {
  userId: number;
  phone: string;
  name: string;
  balance: number;
  message: string;
}

export interface WalletResponse {
  userId: number;
  balance: number;
  message: string;
}

export interface CallResponse {
  callId: number;
  status: string;
  startTime: string;
  balance: number;
  message: string;
}

export interface HeartbeatResponse {
  callId: number;
  elapsedSeconds: number;
  totalCharged: number;
  balance: number;
  status: string;
  message: string;
}

export interface EndCallResponse {
  callId: number;
  status: string;
  endTime: string;
  elapsedSeconds: number;
  totalCharged: number;
  balance: number;
  message: string;
}

export async function sendOtp(phone: string): Promise<string> {
  const response = await fetch(`${API_BASE_URL}/api/auth/send-otp`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ phone }),
  });

  const message = await response.text();

  if (!response.ok) {
    throw new Error(message || 'Failed to send OTP');
  }

  return message;
}

export async function verifyOtp(
  phone: string,
  otp: string,
): Promise<AuthResponse> {
  const response = await fetch(`${API_BASE_URL}/api/auth/verify-otp`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ phone, otp }),
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(data.message || 'OTP verification failed');
  }

  return data as AuthResponse;
}

export async function topUpWallet(
  userId: number,
  amount: number,
): Promise<WalletResponse> {
  const response = await fetch(`${API_BASE_URL}/api/wallet/top-up`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ userId, amount }),
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(data.message || 'Wallet top-up failed');
  }

  return data as WalletResponse;
}

export async function startCall(
  userId: number,
  listenerId: number,
): Promise<CallResponse> {
  const response = await fetch(`${API_BASE_URL}/api/calls/start`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ userId, listenerId }),
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(data.message || 'Unable to start call');
  }

  return data as CallResponse;
}

export async function sendHeartbeat(
  callId: number,
): Promise<HeartbeatResponse> {
  const response = await fetch(`${API_BASE_URL}/api/calls/heartbeat`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ callId }),
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(data.message || 'Heartbeat failed');
  }

  return data as HeartbeatResponse;
}

export async function endCall(
  callId: number,
): Promise<EndCallResponse> {
  const response = await fetch(
    `${API_BASE_URL}/api/calls/${callId}/end`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
    },
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(data.message || 'Unable to end call');
  }

  return data as EndCallResponse;
}
