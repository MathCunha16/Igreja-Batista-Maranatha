import { api } from '@/api/client';
import type { BillingViewResponse, PixViewResponse } from '../types';

export const billingApi = {
  /** GET /billings/{id} */
  getById: async (billingId: string): Promise<BillingViewResponse> => {
    const { data } = await api.get(`/billings/${billingId}`);
    return data;
  },

  /** GET /billings/{id}/pix-qr-code */
  getPixData: async (billingId: string): Promise<PixViewResponse> => {
    const { data } = await api.get(`/billings/${billingId}/pix-qr-code`);
    return data;
  },

  /** GET /billings/guest/{id} */
  getGuestById: async (billingId: string): Promise<BillingViewResponse> => {
    const { data } = await api.get(`/billings/guest/${billingId}`);
    return data;
  },

  /** GET /billings/guest/{id}/pix-qr-code */
  getGuestPixData: async (billingId: string): Promise<PixViewResponse> => {
    const { data } = await api.get(`/billings/guest/${billingId}/pix-qr-code`);
    return data;
  },
};
