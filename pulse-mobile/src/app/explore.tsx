
import { router, useLocalSearchParams } from 'expo-router';
import { useState } from 'react';
import {
  Alert,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  View,
} from 'react-native';
import { startCall, topUpWallet } from '../services/api';

export default function ExploreScreen() {
  const params = useLocalSearchParams();

  const userId = Number(params.userId);
  const name = typeof params.name === 'string' ? params.name : 'User';

  const [balance, setBalance] = useState(
    typeof params.balance === 'string' ? Number(params.balance) : 0,
  );

  const [amount, setAmount] = useState('5');
  const [loading, setLoading] = useState(false);

  const handleTopUp = async () => {
    const topUpAmount = Number(amount);

    if (!Number.isFinite(userId) || userId <= 0) {
      Alert.alert('Error', 'Invalid user. Please log in again.');
      return;
    }

    if (!Number.isFinite(topUpAmount) || topUpAmount <= 0) {
      Alert.alert('Invalid Amount', 'Enter a valid top-up amount.');
      return;
    }

    try {
      setLoading(true);

      const response = await topUpWallet(userId, topUpAmount);

      setBalance(Number(response.balance));

      Alert.alert(
        'Top-up Successful',
        response.message || 'Wallet updated successfully.',
      );
    } catch (error) {
      Alert.alert(
        'Top-up Failed',
        error instanceof Error ? error.message : 'Unable to top up wallet.',
      );
    } finally {
      setLoading(false);
    }
  };

  const handleStartCall = async () => {
    if (!Number.isFinite(userId) || userId <= 0) {
      Alert.alert('Error', 'Invalid user. Please log in again.');
      return;
    }

    if (balance <= 0) {
      Alert.alert('Insufficient Balance', 'Please top up your wallet first.');
      return;
    }

    try {
      setLoading(true);

      const call = await startCall(userId, 1);

      setBalance(Number(call.balance));

      router.push({
        pathname: '/call',
        params: {
          callId: String(call.callId),
          balance: String(call.balance),
          startTime: call.startTime,
        },
      });
    } catch (error) {
      Alert.alert(
        'Call Failed',
        error instanceof Error ? error.message : 'Unable to start call.',
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <View style={styles.container}>
      <Text style={styles.title}>Pulse</Text>
      <Text style={styles.welcome}>Welcome, {name}</Text>

      <View style={styles.walletCard}>
        <Text style={styles.walletLabel}>Wallet Balance</Text>
        <Text style={styles.balance}>₹{balance.toFixed(2)}</Text>
      </View>

      <Text style={styles.sectionTitle}>Add Money</Text>

      <TextInput
        style={styles.input}
        placeholder="Enter amount"
        keyboardType="decimal-pad"
        value={amount}
        onChangeText={setAmount}
        editable={!loading}
      />

      <TouchableOpacity
        style={[styles.button, loading && styles.disabledButton]}
        onPress={handleTopUp}
        disabled={loading}
      >
        <Text style={styles.buttonText}>
          {loading ? 'Processing...' : 'Top Up Wallet'}
        </Text>
      </TouchableOpacity>

      <Text style={styles.sectionTitle}>Available Listener</Text>

      <View style={styles.listenerCard}>
        <View style={styles.avatar}>
          <Text style={styles.avatarText}>A</Text>
        </View>

        <View style={styles.listenerInfo}>
          <Text style={styles.listenerName}>Asha</Text>
          <Text style={styles.listenerStatus}>Available</Text>
        </View>
      </View>

      <TouchableOpacity
        style={[styles.button, loading && styles.disabledButton]}
        onPress={handleStartCall}
        disabled={loading}
      >
        <Text style={styles.buttonText}>
          {loading ? 'Please wait...' : 'Start Call'}
        </Text>
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 25,
    justifyContent: 'center',
    backgroundColor: '#FFFFFF',
  },
  title: {
    fontSize: 32,
    fontWeight: 'bold',
    color: '#5B4BDB',
    textAlign: 'center',
  },
  welcome: {
    fontSize: 18,
    textAlign: 'center',
    marginTop: 10,
    marginBottom: 25,
  },
  walletCard: {
    backgroundColor: '#F1EFFF',
    padding: 25,
    borderRadius: 15,
    alignItems: 'center',
    marginBottom: 25,
  },
  walletLabel: {
    fontSize: 16,
    color: '#555555',
  },
  balance: {
    fontSize: 32,
    fontWeight: 'bold',
    color: '#5B4BDB',
    marginTop: 8,
  },
  sectionTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 12,
    marginTop: 15,
  },
  input: {
    borderWidth: 1,
    borderColor: '#DDDDDD',
    borderRadius: 10,
    padding: 14,
    fontSize: 16,
    marginBottom: 12,
  },
  listenerCard: {
    flexDirection: 'row',
    alignItems: 'center',
    padding: 15,
    borderWidth: 1,
    borderColor: '#EEEEEE',
    borderRadius: 12,
    marginBottom: 20,
  },
  avatar: {
    width: 48,
    height: 48,
    borderRadius: 24,
    backgroundColor: '#5B4BDB',
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatarText: {
    color: '#FFFFFF',
    fontSize: 22,
    fontWeight: 'bold',
  },
  listenerInfo: {
    marginLeft: 15,
  },
  listenerName: {
    fontSize: 17,
    fontWeight: 'bold',
  },
  listenerStatus: {
    color: 'green',
    marginTop: 4,
  },
  button: {
    backgroundColor: '#5B4BDB',
    padding: 16,
    borderRadius: 10,
    alignItems: 'center',
  },
  disabledButton: {
    opacity: 0.6,
  },
  buttonText: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: 'bold',
  },
});
