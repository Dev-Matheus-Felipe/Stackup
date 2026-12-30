import { JwtPayload } from "jwt-decode";

export interface MyToken extends JwtPayload {
  avatar: string;
  username: string;
  expiresAt?: number
  codeExp?: number
}

export type TokenType = "ACCESS" | "PENDING";