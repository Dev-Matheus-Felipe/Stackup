"use client"

import { differenceInSeconds, fromUnixTime } from "date-fns";
import { useEffect, useState } from "react";

function getRemainingTime(exp: number) {
  const expirationTime = fromUnixTime(exp);
  const restante = Math.max(0, differenceInSeconds(expirationTime, new Date()));

  const minutes = String(Math.floor(restante / 60)).padStart(2, "0");;
  const seconds = String(restante % 60).padStart(2, "0");

  return {
    minutes,
    seconds,
    isExpired: restante === 0,
  };
}

export default function CodeExpiration({exp} : {exp: number}){
  
  const [data, setData] = useState<{minutes: String, seconds:String, isExpired: boolean} | null>(null);

  useEffect(() => {
    const interval = setInterval(() => {
      const restante = getRemainingTime(exp);
      
      if(restante.isExpired){
        clearInterval(interval);
      } 

      setData(restante);
    }, 1000);

    return () => clearInterval(interval);
  });
  
  return (
    <>
      { !data?.isExpired
        ? <p className="text-(--color) text-xs">{data?.minutes}:{data?.seconds}</p>
        : <p className="text-red-600 font-medium text-xs">Expired!</p>
      }
    </>
  );
}