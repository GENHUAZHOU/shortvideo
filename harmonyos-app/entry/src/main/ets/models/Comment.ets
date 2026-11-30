import { User } from './User';

// 评论实体
export interface Comment {
  id: string;
  videoId: string;
  user: User;
  content: string;
  likeCount: number;
  liked: boolean;
  replyTo: string;
  createdAt: number;
}

export class CommentItem implements Comment {
  id: string = '';
  videoId: string = '';
  user: User;
  content: string = '';
  likeCount: number = 0;
  liked: boolean = false;
  replyTo: string = '';
  createdAt: number = 0;

  constructor(user: User) {
    this.user = user;
  }
}
