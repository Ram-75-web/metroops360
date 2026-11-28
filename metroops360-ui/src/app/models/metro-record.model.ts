export interface MetroRecordResponse {
  id: number;
  recordName: string;
  stationCode: string;
  stationName: string | null;
}

export interface CreateRecordRequest {
  recordName: string;
  stationCode: string;
}

export interface UpdateRecordRequest {
  recordName: string;
}

export interface PagedResponse<T> {
  content: T[];
  pageNo: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
  first: boolean;
}
