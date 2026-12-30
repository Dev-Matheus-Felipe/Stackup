"server-only";

import { ApiErrorType } from "@/types/api";

const API_URL = process.env.API_URL;
const API_PORT = process.env.API_PORT;

export const HANDLED_STATUS = [409, 401, 429];

export class ApiError extends Error {
  ok: boolean;
  statusCode: number;
  
  constructor(body: ApiErrorType){
    super(body.message);
    this.statusCode = body.statusCode;
    this.ok = false;
  }
}

export default async function apiFetch<T>({
  endpoint,
  options,
  token,

}: {
  endpoint: string,
  options: RequestInit,
  token: string | null,

}): Promise<T> {
  const full_endpoint = `http://${API_URL}:${API_PORT}${endpoint}`;

  const headers = {
    "Content-Type": "application/json",
    ...(token && {"Authorization" : `Bearer ${token}`}),
    ...(options.headers && {...options.headers} as Record<string, string>)
  }

  const apiRes =  await fetch(full_endpoint, { 
    ...options,
    headers, 
  });

  const res =  await apiRes.json().catch(() => null); 

  if(!apiRes.ok){
    throw new ApiError(res as ApiErrorType);
  } 

  return res as T;
}
