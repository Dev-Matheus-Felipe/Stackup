import CommentsComponent from "@/components/posts/comments"
import PostComponent from "@/components/posts/post"
import NewCommentForm from "./newCommentForm"

export default function MainContent({postId} : {postId: string}){

  return (
    <main className="w-full flex-1 min-h-0 xl:grid grid-cols-[55%_45%] gap-2 grid-rows-[minmax(0,1fr)]">
    
      {/* POST */}
      <PostComponent postId={postId} />

      {/* COMMENTS */}
      <div className="flex flex-col gap-5 max-xl:pt-10 flex-1 min-h-0">
        <CommentsComponent postId={postId} />

        {/* COMMENT FORM */}
        <NewCommentForm postId={postId} />
      </div>
    </main>
  )
}