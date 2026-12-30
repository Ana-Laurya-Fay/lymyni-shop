// Shapes of the JSON the backend sends (they mirror the Java DTOs)

export type Role = 'ADMIN' | 'VENDOR' | 'CUSTOMER';

export type Me = {
  username: string;
  role: Role;
  customerId: number | null;
  vendorId: number | null;
};

export type Product = {
  id: number;
  sku: string;
  name: string;
  description: string | null;
  price: number;
  quantity: number;
  status: 'IN_STOCK' | 'OUT_OF_STOCK';
  level: 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | null;
  startsAt: string | null;
  vendorId: number;
  vendorName: string;
  categoryId: number;
  categoryName: string;
};
