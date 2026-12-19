"use client"

import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar"
import { Link as LinkIcon  } from "lucide-react"
import Link from "next/link"
import DynamicCodeEditor from "../codeEditor/dynamicCodeEditor";
import { useQuery } from "@tanstack/react-query";
import { getData } from "@/lib/actions/main";
import { Post } from "@/types/posts";
import { useRouter } from "next/navigation";
import { useEffect } from "react";
import { getUserIconColor } from "@/lib/general";
import { ApiDataResponse } from "@/types/api";
import { Skeleton } from "../ui/skeleton";
import PostHeader from "./postHeader";
import { toast } from "sonner";

export default function PostComponent({postId} : {postId: string}){
  const router = useRouter();

  const { data: res, isLoading, error } = useQuery({
    queryKey: ["post", postId],
    queryFn: () => getData<ApiDataResponse<Post>>({ endpoint: `/posts/${postId}` }),
    staleTime: 1000 * 60 * 2
  });

  const failed = !isLoading && (error || !res?.ok);

  useEffect(() => {
    if (failed) router.push("/");
  }, [failed, router]);

  if (failed){
    return (
      <div className="w-full h-full flex-1 justify-center items-center flex flex-col border border-(--border) py-13 rounded">
        <h1 className="sm:text-2xl font-bold">Post Unavaliable</h1>
        <p className="text-(--muted) sm:text-sm text-xs underline">We couldn't reach the post, please try again later.</p>
      </div>
    );
  
  } else if(isLoading || !res){
    return <Skeleton className="w-full h-full rounded bg-(--loading-color)" />
  }

  const post = res.data;

  const { avatar, username } = post.author;
  const UserAvatar = avatar.startsWith("https://") ? avatar : getUserIconColor({number: avatar});

  function copyLink(){
    toast.success("linked copied successfully.");
    navigator.clipboard.writeText(window.location.href);
  }

  return (
    <div 
      className={`flex flex-col col-span-1 gap-3 es:p-7 p-5 rounded border justify-between border-(--border) h-fit overflow-auto 
      max-h-full bg-(--surface)  min-h-0`}
    >

      <div className="flex flex-col gap-5 min-h-0">
        {/* HEADER */}
        <PostHeader tags={post.tags} likedBy={post.likedBy} postId={postId} />

        {/* BODY */}
        { post.body }

        {/* CODE */}
        { (post.code && post.code?.length >= 1) && (
          <div className="flex-1 min-h-0 overflow-auto">
              <DynamicCodeEditor value={post.code} readonly={true} onChange={() => {}} />
          </div>
        )}
      </div>


      {/* FOOT */}
      <div className="flex items-center justify-between w-full pt-5 border-t border-(--border)">
        <div className="flex items-center gap-5">
          <Link className="rounded-full cursor-pointer" href={"/profile"}>
            <Avatar className={"w-10 h-10 hover:opacity-60"}>
              { UserAvatar.startsWith("https://") &&
                <AvatarImage
                    src={UserAvatar} 
                    alt={username} 
                    
                  /> 
              }

              <AvatarFallback className={!UserAvatar.startsWith("https://")  ? UserAvatar : ""}>
                  {username.split("-")[0][0] + (username.split("-")[1]?.[0] ?? "")}
                </AvatarFallback>
            </Avatar  >
          </Link>

          <div className="flex flex-col text-(--muted) text-xs">
            <p>Asked by</p>
            <h2 className="text-(--opposite) text-">{username}</h2>
          </div>
        </div>

        <div className="flex items-center gap-2 text-(--muted) text-sm hover:text-(--orange) cursor-pointer">
          <LinkIcon size={16} />
          <p onClick={() => copyLink()}>Share</p>
        </div>
      </div>
    </div>
  );
}