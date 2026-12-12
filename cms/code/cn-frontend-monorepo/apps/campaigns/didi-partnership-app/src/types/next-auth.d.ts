import type { DefaultSession } from 'next-auth';

declare module 'next-auth' {
  interface Session {
    user: {
      role?: string;
      id?: string;
      isLinked?: boolean;
    } & DefaultSession['user'];
  }

  interface User {
    role?: string;
    id?: string;
    isLinked?: boolean;
  }
}

declare module 'next-auth/jwt' {
  interface JWT {
    role?: string;
    id?: string;
    isLinked?: boolean;
  }
}
