import { UserOverview } from "./users";

export interface PostOverview {
  id: number,
  title: string,
  body: string,
  createdAt: Date,

  author: UserOverview,
  tags: string[],

  likes: number,
  iLiked: boolean,
  commentsCount: number,
}


export interface Post {
  id: number,
  title: string,
  body: string,
  code: string | null,
  codeType: string,
  createdAt: Date,

  likedBy: number[],
  author: UserOverview,
  tags: string[],

}


export interface PostProfile {
  id: number,
  title: string,
  createdAt: Date,
  type: "post",
  responses: number
}