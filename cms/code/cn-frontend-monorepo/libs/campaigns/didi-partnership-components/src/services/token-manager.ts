import Redis from 'ioredis';
import { jwtDecode } from 'jwt-decode';
export type AccessTokenPayload = {
  AltCustID: string;
  client_id: string;
  exp: number;
  iat: number;
};

const REDIS_KEY_PREFIX = 'didi-fe:';
const getRedisClient = () => {
  return new Redis({
    host: process.env.REDIS_HOST,
    port: Number(process.env.REDIS_PORT) || 6379,
    username: process.env.REDIS_USER,
    password: process.env.REDIS_PASSWORD,
    lazyConnect: true,
    keyPrefix: REDIS_KEY_PREFIX,
  });
};

export const REFRESH_TOKEN_EXPIRY =
  Number(process.env.REFRESH_TOKEN_EXPIRY) || 60 * 60 * 24;

class TokenManager {
  private redis: Redis;

  constructor() {
    this.redis = getRedisClient();
  }

  getRefreshTokenKey(sessionId: string) {
    return [sessionId, 'rt'].join(':');
  }

  async setTokenPair(
    sessionId: string,
    tokenPair: {
      accessToken: string;
      refreshToken: string;
    }
  ) {
    await this.setAccessToken(sessionId, tokenPair.accessToken);
    await this.setRefreshToken(
      this.getRefreshTokenKey(sessionId),
      tokenPair.refreshToken
    );
  }

  async setAccessToken(key: string, accessToken: string) {
    try {
      const decodedToken = jwtDecode<AccessTokenPayload>(accessToken);
      const exp = decodedToken.exp - Math.floor(Date.now() / 1000);
      if (exp < 0) {
        return;
      }
      await this.redis.setex(key, exp, accessToken);
    } catch (err) {
      console.error('setTokenPair error', err);
    }
  }

  async getAccessToken(key: string) {
    const accessToken = await this.redis.get(key);
    if (!accessToken) {
      return null;
    }
    return accessToken;
  }

  async setRefreshToken(key: string, refreshToken: string) {
    await this.redis.setex(key, REFRESH_TOKEN_EXPIRY, refreshToken);
  }

  async getRefreshToken(key: string) {
    const refreshToken = await this.redis.get(key);
    if (!refreshToken) {
      return null;
    }
    return refreshToken;
  }
}

export const tokenManager = new TokenManager();
