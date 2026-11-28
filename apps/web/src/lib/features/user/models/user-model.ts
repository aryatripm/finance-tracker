export type UserResponse = {
  id: string;
  email: string;
  username: string;
  roles?: {
    id: string;
    name: string;
    modules?: {
      id: number;
      name: string;
      permissions: string[];
    }[];
  }[];
  role: {
    id: string;
    name: string;
    modules?: {
      id: number;
      name: string;
      permissions: string[];
    }[];
  };
};

export type UpdateRoleRequest = {
  userId: string;
  roleIds?: string[];
  roleId?: string;
};
