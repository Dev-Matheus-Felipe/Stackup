"use client";

import newLikeAction from "@/lib/actions/post/like";
import useUserInfo from "@/lib/hooks/useUserInfo";
import { Bookmark, Clock4, Heart } from "lucide-react";
import { startTransition, useEffect, useOptimistic, useState } from "react";
import { toast } from "sonner";

export default function PostHeader({
  tags,
  likedBy,
  postId,
}: {
  tags: string[];
  likedBy: number[];
  postId: string;
}) {
  const [likes, setLikes] = useState<number[]>(likedBy);
  const [optimistic, setOptimistic] = useOptimistic(likes);
  const { id } = useUserInfo();

  
  const isLiked = id != null && optimistic.find(l => l == id);
  
  function handleLike() {
    if (id == null) return;
    
    startTransition(async () => {
      setOptimistic((prev) => prev.includes(id) ? prev.filter((p) => p !== id) : [...prev, id]);
    
      const newValue = await newLikeAction<number[]>({ postId });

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
    <div className="w-full flex flex-col border-b border-(--border) pb-5">
      <div className="flex gap-3 items-center w-full relative">

        {/* TAGS */}
        { tags.map(t => (
          <p key={t} className="text-(--orange-dark) px-3.5 py-1 rounded bg-(--orange)/20 text-xs font-bold">{t}</p>

          ))
        }

        <Bookmark 
          size={21} 
          className="hover:text-(--orange) hover:fill-(--orange) cursor-pointer absolute right-0 top-1/2 -translate-y-1/2" 
        />

        <button className="cursor-pointer" onClick={()=> handleLike()}>
          <Heart 
            size={21} 
            className={`hover:text-red-500 hover:fill-red-500 absolute right-8 top-1/2 -translate-y-1/2 
            ${isLiked && "fill-red-500! text-red-500"}`} 
          />
        </button>
      </div>

      <h1 className="lg:text-2xl font-bold mt-6 mb-2">How does create login with both oauth2 and credentials with spring boot?</h1>

      <div className="flex items-cneter gap-5">
        <div className="flex items-center gap-2">
          <Clock4 size={14} color="var(--muted)" />
          <p className="text-(--muted) text-sm">Asked 4 days ago</p>
        </div>

        <div className="flex items-center gap-2">
          <Heart size={14} color="var(--muted)" />
          <p className="text-(--muted) text-sm">{optimistic.length} Likes</p>
        </div>
      </div>
    </div>
  );
}