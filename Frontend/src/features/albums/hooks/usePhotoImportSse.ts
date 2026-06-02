import { useEffect, useState, useRef, useCallback } from "react";
import type { PhotoImportEvent } from "../types";
import { useAuthStore } from "../../../store/useAuthStore";

export function usePhotoImportSse(
  albumId: string,
  onImportFinished: (status: string, errorMessage?: string | null) => void,
) {
  const [isConnected, setIsConnected] = useState(false);
  const [connectionError, setConnectionError] = useState<string | null>(null);
  const [hasFinished, setHasFinished] = useState(false);
  const activeReaderRef = useRef<ReadableStreamDefaultReader<Uint8Array> | null>(null);
  const accessToken = useAuthStore((state) => state.accessToken);

  const onImportFinishedRef = useRef(onImportFinished);
  useEffect(() => {
    onImportFinishedRef.current = onImportFinished;
  }, [onImportFinished]);

  const hasFinishedRef = useRef(hasFinished);
  useEffect(() => {
    hasFinishedRef.current = hasFinished;
  }, [hasFinished]);

  const disconnect = useCallback(() => {
    if (activeReaderRef.current) {
      activeReaderRef.current.cancel().catch(() => {});
      activeReaderRef.current = null;
    }
    setIsConnected(false);
  }, []);

  const connect = useCallback(async () => {
    // Prevent multiple connections
    if (activeReaderRef.current) {
      return;
    }

    setHasFinished(false);
    hasFinishedRef.current = false;

    const baseUrl = import.meta.env.VITE_API_URL || "http://localhost:8080/api/v1";
    const url = `${baseUrl}/notifications/photo-importer/subscribe`;

    try {
      const headers: Record<string, string> = {
        "Accept": "text/event-stream",
      };
      if (accessToken) {
        headers["Authorization"] = `Bearer ${accessToken}`;
      }

      const response = await fetch(url, {
        headers,
        method: "GET",
      });

      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }

      setIsConnected(true);
      setConnectionError(null);

      const reader = response.body?.getReader();
      if (!reader) {
        throw new Error("ReadableStream não suportado pelo navegador.");
      }
      activeReaderRef.current = reader;

      const decoder = new TextDecoder();
      let buffer = "";

      while (true) {
        const { value, done } = await reader.read();
        if (done) {
          break;
        }

        buffer += decoder.decode(value, { stream: true });
        const lines = buffer.split("\n");
        buffer = lines.pop() || "";

        for (const line of lines) {
          const trimmed = line.trim();
          if (trimmed.startsWith("data:")) {
            const dataContent = trimmed.slice(5).trim();
            
            // Skip the connection event confirmation that is not JSON
            if (dataContent === "connected") {
              continue;
            }

            try {
              const eventData: PhotoImportEvent = JSON.parse(dataContent);
              
              // Only trigger callback if the event corresponds to this album
              if (eventData.albumId === albumId) {
                setHasFinished(true);
                hasFinishedRef.current = true;
                onImportFinishedRef.current(eventData.status, eventData.errorMessage);
              }
            } catch (e) {
              console.warn("Falha ao analisar evento SSE como JSON:", dataContent, e);
            }
          }
        }
      }
    } catch (error) {
      console.error("SSE Connection failed:", error);
      const errorMessage = error instanceof Error ? error.message : "Falha na conexão de tempo real.";
      setConnectionError(errorMessage);
      setIsConnected(false);
    } finally {
      activeReaderRef.current = null;
      setIsConnected(false);
    }
  }, [albumId, accessToken]);

  useEffect(() => {
    let active = true;
    let timeoutId: ReturnType<typeof setTimeout> | undefined = undefined;

    const startConnection = async () => {
      if (!active) return;
      await connect();
      // If we got disconnected and are still active, and we haven't finished, retry after 5 seconds
      if (active && !hasFinishedRef.current) {
        timeoutId = setTimeout(startConnection, 5000);
      }
    };

    startConnection();

    return () => {
      active = false;
      clearTimeout(timeoutId);
      disconnect();
    };
  }, [connect, disconnect]);

  return {
    isConnected,
    connectionError,
    reconnect: connect,
    disconnect,
  };
}
