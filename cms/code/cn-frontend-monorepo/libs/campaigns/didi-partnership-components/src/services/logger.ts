import { TRANSACTION_ID_NAME } from '../constants';
import { headers } from 'next/headers';
import pino from 'pino';

export const logger = pino({
  timestamp: pino.stdTimeFunctions.isoTime,
  level: process.env.LOG_LEVEL || 'info',
  formatters: {
    level(label: string, _number: number) {
      return { level: label };
    },
  },
});

export async function getTransactionId(): Promise<string> {
  const header = await headers();
  const transIdName = TRANSACTION_ID_NAME;
  const requestId = header.get(transIdName);
  if (requestId) {
    return requestId;
  }

  const txId = crypto.randomUUID();
  return txId;
}
