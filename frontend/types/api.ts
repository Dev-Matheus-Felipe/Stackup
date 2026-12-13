import { TokenType } from "./token"

export interface ApiResponse {
    ok: boolean,
    status: number,
    message: string,
}

export interface ApiDataResponse<T> extends ApiResponse {
    data: T
}

export interface ApiAuthResponse extends ApiResponse {
    tokenType: TokenType,
    token: string
}

export interface ApiInfinityResponse<T> extends ApiDataResponse<T> {
    hasNext: boolean,
}