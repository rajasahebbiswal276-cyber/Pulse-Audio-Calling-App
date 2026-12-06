
import { router, useLocalSearchParams } from 'expo-router';
import { useEffect, useRef, useState } from 'react';
import {
    Alert,
    StyleSheet,
    Text,
    TouchableOpacity,
    View,
} from 'react-native';
import { endCall, sendHeartbeat } from '../services/api';

export default function CallScreen() {
  const params = useLocalSearchParams();

  const callId = Number(params.callId);
  const initialBalance = Number(params.balance);

  const [elapsedSeconds, setElapsedSeconds] = useState(0);
  const [balance, setBalance] = useState(initialBalance);
  const [totalCharged, setTotalCharged] = useState(0);
  const [finished, setFinished] = useState(false);
  const [ending, setEnding] = useState(false);
  const [finalMessage, setFinalMessage] = useState('');

  const heartbeatInProgress = useRef(false);
  const callFinished = useRef(false);

  // Update displayed elapsed time every second.
  useEffect(() => {
    if (finished) return;

    const timer = setInterval(() => {
      setElapsedSeconds(previous => previous + 1);
    }, 1000);

    return () => clearInterval(timer);
  }, [finished]);

  // Contact the backend every 15 seconds.
  useEffect(() => {
    if (finished || !Number.isFinite(callId) || callId <= 0) {
      return;
    }

    const heartbeatTimer = setInterval(async () => {
      if (heartbeatInProgress.current || callFinished.current) {
        return;
      }

      try {
        heartbeatInProgress.current = true;

        const response = await sendHeartbeat(callId);

        setElapsedSeconds(response.elapsedSeconds);
        setBalance(Number(response.balance));
        setTotalCharged(Number(response.totalCharged));

        const status = response.status.toUpperCase();

        if (
          Number(response.balance) <= 0 ||
          status.includes('END') ||
          status.includes('COMPLETED')
        ) {
          callFinished.current = true;
          setFinished(true);
          setFinalMessage(
            response.message || 'The call has ended.',
          );
        }
      } catch (error) {
        Alert.alert(
          'Connection Error',
          error instanceof Error
            ? error.message
            : 'Unable to contact the server.',
        );
      } finally {
        heartbeatInProgress.current = false;
      }
    }, 15000);

    return () => clearInterval(heartbeatTimer);
  }, [callId, finished]);

  const handleEndCall = async () => {
    if (ending || callFinished.current) return;

    try {
      setEnding(true);

      const response = await endCall(callId);

      callFinished.current = true;
      setFinished(true);

      setElapsedSeconds(response.elapsedSeconds);
      setBalance(Number(response.balance));
      setTotalCharged(Number(response.totalCharged));
      setFinalMessage(response.message || 'Call ended successfully.');
    } catch (error) {
      Alert.alert(
        'Unable to End Call',
        error instanceof Error
          ? error.message
          : 'Please try again.',
      );
    } finally {
      setEnding(false);
    }
  };

  const formatTime = (seconds: number) => {
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;

    return `${String(minutes).padStart(2, '0')}:${String(
      remainingSeconds,
    ).padStart(2, '0')}`;
  };

  if (!Number.isFinite(callId) || callId <= 0) {
    return (
      <View style={styles.container}>
        <Text style={styles.title}>Invalid Call</Text>
        <TouchableOpacity
          style={styles.button}
          onPress={() => router.back()}
        >
          <Text style={styles.buttonText}>Go Back</Text>
        </TouchableOpacity>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <Text style={styles.appName}>Pulse</Text>

      <View style={styles.listenerAvatar}>
        <Text style={styles.avatarText}>A</Text>
      </View>

      <Text style={styles.listenerName}>Asha</Text>

      <Text style={styles.callStatus}>
        {finished ? 'Call Finished' : 'Connected'}
      </Text>

      <View style={styles.infoCard}>
        <Text style={styles.label}>Call Duration</Text>
        <Text style={styles.duration}>
          {formatTime(elapsedSeconds)}
        </Text>

        <View style={styles.separator} />

        <Text style={styles.label}>Remaining Balance</Text>
        <Text style={styles.balance}>
          ₹{balance.toFixed(2)}
        </Text>

        <View style={styles.separator} />

        <Text style={styles.label}>Total Charged</Text>
        <Text style={styles.charged}>
          ₹{totalCharged.toFixed(2)}
        </Text>
      </View>

      {finished ? (
        <>
          <Text style={styles.finishedMessage}>
            {finalMessage}
          </Text>

          <TouchableOpacity
            style={styles.button}
            onPress={() => router.back()}
          >
            <Text style={styles.buttonText}>
              Back to Explore
            </Text>
          </TouchableOpacity>
        </>
      ) : (
        <TouchableOpacity
          style={[
            styles.endButton,
            ending && styles.disabledButton,
          ]}
          onPress={handleEndCall}
          disabled={ending}
        >
          <Text style={styles.buttonText}>
            {ending ? 'Ending Call...' : 'End Call'}
          </Text>
        </TouchableOpacity>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    padding: 25,
    backgroundColor: '#FFFFFF',
  },
  appName: {
    fontSize: 30,
    fontWeight: 'bold',
    color: '#5B4BDB',
    marginBottom: 35,
  },
  listenerAvatar: {
    width: 110,
    height: 110,
    borderRadius: 55,
    backgroundColor: '#5B4BDB',
    justifyContent: 'center',
    alignItems: 'center',
  },
  avatarText: {
    fontSize: 48,
    fontWeight: 'bold',
    color: '#FFFFFF',
  },
  listenerName: {
    fontSize: 26,
    fontWeight: 'bold',
    marginTop: 18,
  },
  callStatus: {
    fontSize: 15,
    color: 'green',
    marginTop: 6,
    marginBottom: 25,
  },
  infoCard: {
    width: '100%',
    maxWidth: 380,
    backgroundColor: '#F5F3FF',
    padding: 22,
    borderRadius: 16,
    alignItems: 'center',
  },
  label: {
    fontSize: 15,
    color: '#666666',
  },
  duration: {
    fontSize: 34,
    fontWeight: 'bold',
    color: '#5B4BDB',
    marginTop: 5,
  },
  balance: {
    fontSize: 28,
    fontWeight: 'bold',
    color: '#16803C',
    marginTop: 5,
  },
  charged: {
    fontSize: 24,
    fontWeight: 'bold',
    marginTop: 5,
  },
  separator: {
    height: 1,
    backgroundColor: '#DDDDDD',
    width: '100%',
    marginVertical: 16,
  },
  endButton: {
    width: '100%',
    maxWidth: 380,
    backgroundColor: '#DC3545',
    padding: 17,
    borderRadius: 12,
    alignItems: 'center',
    marginTop: 30,
  },
  button: {
    width: '100%',
    maxWidth: 380,
    backgroundColor: '#5B4BDB',
    padding: 17,
    borderRadius: 12,
    alignItems: 'center',
    marginTop: 25,
  },
  disabledButton: {
    opacity: 0.6,
  },
  buttonText: {
    color: '#FFFFFF',
    fontSize: 17,
    fontWeight: 'bold',
  },
  finishedMessage: {
    textAlign: 'center',
    color: '#555555',
    marginTop: 20,
  },
});
