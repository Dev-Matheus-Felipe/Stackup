"use server"

import { cookies } from "next/headers";
import apiFetch from "../apiFetch"
import { getCookie } from "../token";
import { cacheLife, cacheTag } from "next/cache";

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
  
  if(cache){
    return await getCached<T>({endpoint, cache, token});
  }
  
  return await apiFetch<T>({endpoint, options: {method: "GET"}, token});
}


export async function logoutAction(){
  const req = await cookies();
  req.delete("stackup_token");
}


