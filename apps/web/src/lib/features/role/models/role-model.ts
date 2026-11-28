export type RoleRequest = {
  id?: string;
  name: string;
  modules: {
    moduleId: number;
    permissions: string[];
  }[];
};

export type RoleResponse = {
  id: string;
  name: string;
  modules: {
    id: number;
    name: string;
    permissions: string[];
  }[];
};

export type PermissionResponse = {
  permissions: string[];
};
