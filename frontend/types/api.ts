import { TokenType } from "./token"

export interface ApiErrorType {
    ok: false,
    statusCode: number,
    message: string
}

export interface AuthErros {
    name?: string,
    password?: string,
    email?: string
}

export interface ApiResponse {
    ok: boolean,
    message: string
}

export interface ApiDataResponse<T> extends ApiResponse {
    data: T
}

export interface ApiAuthResponse extends ApiResponse {
    tokenType: TokenType | null,
    access_token: string,
    refreshToken?: string
}


export interface ApiInfinityResponse<T> extends ApiDataResponse<T> {
    hasNext: boolean
}

export type ActionDataResult<T> =
  | (ApiDataResponse<T> & { ok: true })
  | { ok: false; message: string };