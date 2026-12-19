import { UserOverview } from "./users";

export interface Commment {
  id: string,
  created_at: Date,
  likedBy: boolean,
  body: string,
  author: UserOverview
}

export interface CommentProfile {
  id: number,
  body: string,
  createdAt: Date,
  type: "comment"
  likes: number
}