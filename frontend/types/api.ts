export interface ApiResponse {
    success: boolean,
    message: string,
}

export interface ApiDataResponse<T> extends ApiResponse {
    data: T
}

export interface ApiAuthResponse extends ApiResponse {
    token: string
}

export interface ApiInfinityResponse<T> extends ApiDataResponse<T> {
    hasNext: boolean,
}