import { useCallback, useEffect, useState } from 'react';
import { DEFAULT_API_BASE_URL } from '../utils/constants';

const RECONNECT_DELAY_MS = 5000;

/**
 * Builds the WebSocket URL from the same API base the REST client uses.
 * The backend serves the socket outside /api and accepts the JWT as a query
 * parameter because browsers cannot set headers on a WebSocket handshake.
 */
function socketUrl(token) {
  const apiBase = import.meta.env.VITE_API_BASE_URL || DEFAULT_API_BASE_URL;
  const serverBase = apiBase.replace(/\/api\/?$/, '').replace(/\/$/, '');
  const webSocketBase = serverBase.replace(/^http/, 'ws');
  return `${webSocketBase}/ws/notifications?token=${encodeURIComponent(token)}`;
}

/** Listens for live marks/attendance/fee/announcement messages from the server. */
export function useNotifications(token, enabled = true) {
  const [notification, setNotification] = useState(null);

  useEffect(() => {
    if (!token || !enabled || typeof window === 'undefined' || typeof WebSocket === 'undefined') {
      return undefined;
    }

    let socket = null;
    let reconnectTimer = null;
    let disposed = false;

    const connect = () => {
      socket = new WebSocket(socketUrl(token));

      socket.onmessage = (event) => {
        try {
          const payload = JSON.parse(event.data);
          if (payload?.title) {
            setNotification({ ...payload, receivedAt: Date.now() });
          }
        } catch {
          // Ignore malformed messages; they are never shown to the user.
        }
      };

      socket.onerror = () => {
        socket?.close();
      };

      socket.onclose = () => {
        if (!disposed) {
          reconnectTimer = window.setTimeout(connect, RECONNECT_DELAY_MS);
        }
      };
    };

    connect();

    return () => {
      disposed = true;
      if (reconnectTimer) {
        window.clearTimeout(reconnectTimer);
      }
      if (socket) {
        socket.close();
      }
      setNotification(null);
    };
  }, [token, enabled]);

  const clearNotification = useCallback(() => setNotification(null), []);

  return { notification, clearNotification };
}
