"use client"

import newLikeAction from "@/lib/actions/post/like";
import useUserInfo from "@/lib/hooks/useUserInfo";
import { Heart } from "lucide-react"
import { startTransition, useEffect, useOptimistic, useState } from "react";
import { toast } from "sonner";

export default function CommentLike({likedBy, commentId} : {likedBy: boolean, commentId: string}){
  const [likes, setLikes] = useState(likedBy);

  const [optimistic, setOptimistic] = useOptimistic(likes);
  const {id} = useUserInfo();

  const isLiked = id != null && optimistic;

  function handleLike() {
    if (id == null) return;

    startTransition(async () => {
      setOptimistic((prev) => !prev);

      const newValue = await newLikeAction<boolean>({ commentId });

      if (!newValue.ok) {
        toast.error("Something went wrong!");
        return;
      }
      
      setLikes(newValue.data);
    });
  }

  useEffect(() => {
    setLikes(likedBy);
  }, [likedBy]);

  return (
    <button onClick={() => handleLike()}>
      <Heart 
        size={16} 
        className={`hover:text-red-500 hover:fill-red-500 cursor-pointer absolute right-2 top-0
        ${isLiked && "fill-red-500 text-red-500"}`} 
      />
    </button>
  );
}