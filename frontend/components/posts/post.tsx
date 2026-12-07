"use client"

import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar"
import { Bookmark, Clock4, Heart, Link as LinkIcon  } from "lucide-react"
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

export default function PostComponent({postId} : {postId: string}){
  const router = useRouter();

  const { data: res, isLoading, error } = useQuery({
    queryKey: ["post", postId],
    queryFn: () => getData<ApiDataResponse<Post>>({ endpoint: `/posts/${postId}` }),
    staleTime: 1000 * 60 * 2
  });

  const failed = !isLoading && (error || !res?.success);

  useEffect(() => {
    if (failed) router.push("/");
  }, [failed, router]);

  if (failed || !res){
    return (
      <div className="w-full h-full justify-center items-center flex flex-col border border-(--border) py-13 rounded">
        <h1 className="sm:text-2xl font-bold">Post Unavaliable</h1>
        <p className="text-(--muted) sm:text-sm text-xs underline">We couldn't reach the post, please try again later.</p>
      </div>
    );
  
  } else if(isLoading){
    return <Skeleton className="w-full h-70 rounded bg-(--loading-color)" />
  }

  const post = res.data;

  const { avatar, username } = post.author;
  const UserAvatar = avatar.startsWith("https://") ? avatar : getUserIconColor({number: avatar});

  return (
    <div className="flex flex-col w-full gap-5 es:p-7 p-5 rounded border border-(--border) bg-(--surface)">

      {/* HEADER */}
      <div className="w-full flex flex-col border-b border-(--border) pb-5">

        <div className="flex gap-3 items-center w-full relative">

          {/* TAGS */}
          { post.tags.map(t => (
            <p key={t} className="text-(--orange-dark) px-3.5 py-1 rounded bg-(--orange)/20 text-xs font-bold">{t}</p>

            ))
          }

          <Bookmark 
            size={21} 
            className="hover:text-(--orange) hover:fill-(--orange) cursor-pointer absolute right-2 top-1/2 -translate-y-1/2" 
          />

          <Heart 
            size={21} 
            className="hover:text-red-500 hover:fill-red-500 cursor-pointer absolute right-10 top-1/2 -translate-y-1/2" 
          />
        </div>

        <h1 className="lg:text-2xl font-bold mt-6 mb-2">How does create login with both oauth2 and credentials with spring boot?</h1>

        <div className="flex items-cneter gap-5">
          <div className="flex items-center gap-2">
            <Clock4 size={14} color="var(--muted)" />
            <p className="text-(--muted) text-sm">Asked 4 days ago</p>
          </div>

          <div className="flex items-center gap-2">
            <Heart size={14} color="var(--muted)" />
            <p className="text-(--muted) text-sm">{post.likedBy.length} Likes</p>
          </div>
        </div>
      </div>

      {/* BODY */}
      <div>
        { post.body }
      </div>

      {/* CODE */}
      { (post.code && post.code?.length >= 1) &&
        <DynamicCodeEditor value={post.code} readonly={true} onChange={() => {}} />
      }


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
          <p>Share</p>
        </div>
      </div>
    </div>
  );
}