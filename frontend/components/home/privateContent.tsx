"use client"

import { useInfiniteQuery } from "@tanstack/react-query";
import { getData } from "@/lib/actions/main";
import { PostOverview } from "@/types/posts";
import HomePost from "./post";
import { Skeleton } from "../ui/skeleton";
import { useEffect, useRef } from "react";
import { ApiInfinityResponse } from "@/types/api";

export default function PrivateContent(){
  const ref = useRef<HTMLAnchorElement>(null);

  const {
    data,
    fetchNextPage,
    hasNextPage,
    isFetchingNextPage,
    status,

  } = useInfiniteQuery({
    queryKey: ["home","posts"],
    queryFn: ({pageParam}) => getData<ApiInfinityResponse<PostOverview[]>>({endpoint: `/posts/some?amount=10&offset=${pageParam}`}), 
    initialPageParam: 0,

    staleTime: 1000 * 60 * 10,
    getNextPageParam: (lastPage, pages) => lastPage.hasNext ? pages.length : undefined,
  });


  // Organize the posts
  const posts = (data && data.pages.length >= 1) ? data.pages.flatMap(page => page.data) : [];
  console.log(posts)
  // start watching for the element
  useEffect(() => {
    const el = ref.current;
    if(!el || !hasNextPage || isFetchingNextPage) return;

    const observer = new IntersectionObserver(([entry]) => {
      if(entry.isIntersecting){
        fetchNextPage();
      }
    });

    observer.observe(el);
    
    return () => observer.disconnect();
  }, [hasNextPage, posts.length, isFetchingNextPage, fetchNextPage]);

  return (
    <div className="flex-1 flex flex-col gap-10 min-w-0">
      { posts.length == 0 
        ? <p className="text-sm underline">No posts has been created yet.</p>
    
        : posts.map((post, index) => (
          <HomePost post={post} key={post.id} ref={index === (posts.length -1) ? ref : undefined} />
        ))
      }

      { (status === "pending" || isFetchingNextPage) && Array.from({length: 10}, (_, index) => (
        <Skeleton key={index} className="w-full bg-(--loading-color) h-55 rounded" />
      )) }

    </div>
  )
}