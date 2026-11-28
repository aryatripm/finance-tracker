export type ApiKeyResponse = {
  id: number;
  name: string;
  apiKey: string;
  revoked: boolean;
};

export type ApiKeyRequest = {
  name: string;
};
