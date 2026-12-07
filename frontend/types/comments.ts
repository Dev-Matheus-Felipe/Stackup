import { User, UserOverview } from "./users";

export interface Commment {
  id: string,
  created_at: Date,
  likedBy: User[],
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