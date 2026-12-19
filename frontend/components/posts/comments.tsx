"use client"

import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar"
import { getData } from "@/lib/actions/main";
import { getUserIconColor } from "@/lib/general";
import { ApiInfinityResponse } from "@/types/api";
import { Commment } from "@/types/comments";
import { useInfiniteQuery } from "@tanstack/react-query";
import { Heart } from "lucide-react"
import Link from "next/link"
import { useEffect, useRef } from "react";
import { Skeleton } from "../ui/skeleton";

export default function CommentsComponent({postId} : {postId: string}){
  const ref = useRef<HTMLDivElement>(null);

  const { data, isFetchingNextPage,  hasNextPage, fetchNextPage, isLoading, error } = useInfiniteQuery({
    queryKey: ["posts", postId, "comments"],
    queryFn: ({pageParam}) => getData<ApiInfinityResponse<Commment>>({endpoint: `/comments/post/${postId}?offset=${pageParam}&amount=5`}),

    initialPageParam: 0,
    staleTime: 1000 * 60,
    getNextPageParam: (lastPage, pages) => lastPage.hasNext ? pages.length : undefined
  });

  const comments = data?.pages.flatMap(page => page.data) ?? [];

  useEffect(() => {
    const el = ref.current;

    if (!el || isFetchingNextPage || !hasNextPage) return;

    const observer = new IntersectionObserver(([entry]) => {
      if (entry.isIntersecting) {
        fetchNextPage();
      }
    });

    observer.observe(el); 

    return () => observer.disconnect();
  }, [hasNextPage, fetchNextPage, isFetchingNextPage]);

  if(isLoading){
    return (
      <div className="flex flex-col gap-5">
        <Skeleton className="bg-(--loading-color) w-40 h-10 rounded" />

        <div className="flex flex-col gap-7 max-h-100  overflow-scroll p-2 h-min">
          <Skeleton className="bg-(--loading-color) w-full min-h-30 rounded" />
          <Skeleton className="bg-(--loading-color) w-full min-h-30 rounded" />
        </div>
      </div>
    );

  } else if(error){
    return (
      <div className="underline w-full">
        Something Went Wrong, Comments Unavaliable!
      </div>
    );
  }

  return (
    <div className="col-span-1 border-b border-(--border) overflow-scroll">
      <h1 className="mb-5 font-semibold sm:px-3">{comments.length} Response{comments.length != 1 && "s"}</h1>

      <div className="flex flex-col gap-7  sm:p-3 overflow-auto rounded h-min">

        { (comments.length == 0 || !comments)
          ? <p className="text-sm underline">No comments has been created yet.</p> 
          
          : comments.map( c => {
              const { author } = c;

              const userHasIcon = author.avatar.startsWith("https://");
              const userIcon = userHasIcon ? author.avatar : getUserIconColor({number: author.avatar});

              return (
                <div className="bg-(--surface) border border-(--border) p-7 flex flex-col gap-4" key={c.id}>

                    {/* HEADER */}
                    <div className="flex items-center justify-between w-full pb-5 border-b border-(--border) relative">
                      <div className="flex items-start gap-5">
                        <Link className="rounded-full cursor-pointer" href={"/profile"}>
                          <Avatar className={"w-7 h-7"}>
                            { userHasIcon &&
                              <AvatarImage src={userIcon} alt={author.username}  />
                            }

                            <AvatarFallback className={!userHasIcon  ? userIcon : ""}>
                              {author.username.split("-")[0][0]  + (author.username.split("-")[1]?.[0] ?? "")}
                            </AvatarFallback>
                          </Avatar>
                        </Link>

                        <div className="flex flex-col text-(--muted) text-xs">
                          <h2 className="text-(--opposite) text-sm pb-1">{c.author.username}</h2>
                          <p>535 reputarion</p>
                        </div>
                      </div>

                      <Heart 
                        size={16} 
                        className="hover:text-red-500 hover:fill-red-500 cursor-pointer absolute right-2 top-0" 
                      />
                    </div>

                    <p className="text-sm">
                      {c.body}
                    </p>
              </div>
              )
          })
        }


        {hasNextPage && <div ref={ref} className="h-px -mt-7" />}
      </div>  
    </div>
  );
}