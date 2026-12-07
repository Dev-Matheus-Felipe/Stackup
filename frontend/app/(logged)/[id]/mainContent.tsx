import CommentsComponent from "@/components/posts/comments"
import PostComponent from "@/components/posts/post"
import NewCommentForm from "./newCommentForm"

export default function MainContent({postId} : {postId: string}){

  return (
    <main className="w-full flex flex-col gap-10">
      
      {/* POST */}
      <PostComponent postId={postId} />

      {/* COMMENTS */}
      <CommentsComponent postId={postId} />

      {/* COMMENT FORM */}
      <NewCommentForm postId={postId} />
    </main>
  )
}