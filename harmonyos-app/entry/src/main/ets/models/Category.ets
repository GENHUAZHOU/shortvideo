// 一级分类（首页动态 Tab 数据源）
export interface Category {
  id: number;
  name: string;
  icon?: string;
  sort?: number;
  parentId?: number;
  status?: number;
}
