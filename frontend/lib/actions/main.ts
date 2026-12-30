"use server"

import apiFetch, { ApiError } from "../apiFetch";
import { cacheLife, cacheTag } from "next/cache";
import { redirect } from "next/navigation";
import { cookies } from "next/headers";
import { getCookie } from "../token";

type cacheTimeType = "days" | "hours" | "minutes" | "seconds" | "max";

export async function getCached<T>({
  cache,
  token,
  endpoint,

} : {
  cache: {tag: string, time: cacheTimeType }, 
  token: string | null,
  endpoint: string, 

}): Promise<T>{
  "use cache"

  cacheTag(cache.tag);
  cacheLife(cache.time as "default");

  return await apiFetch<T>({endpoint, options: {method: "GET"}, token});
};


export async function getData<T>({
  endpoint,
  cache,

} : {
  endpoint: string, 
  cache?: {tag: string, time: cacheTimeType},

}): Promise<T> {
  const token = await getCookie({cookie_name: "stackup_token"});

  try {
    if(cache){
      return await getCached<T>({endpoint, cache, token});
    }
    
    return await apiFetch<T>({endpoint, options: {method: "GET"}, token});

  } catch (error) {

    if(error instanceof ApiError && error.statusCode == 401){
      redirect("/auth");
    }

    throw error;
  }
}

export async function logoutAction(){
  const req = await cookies();
  req.delete("stackup_token");
}