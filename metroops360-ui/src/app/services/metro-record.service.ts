import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  MetroRecordResponse,
  CreateRecordRequest,
  UpdateRecordRequest,
  PagedResponse
} from '../models/metro-record.model';
import { API_BASE_URL } from '../config/api.config';

@Injectable({
  providedIn: 'root'
})
export class MetroRecordService {
  private readonly http = inject(HttpClient);
  private readonly API_URL = `${API_BASE_URL}/records`;
  getRecords(
    recordName?: string,
    stationCode?: string,
    page: number = 0,
    size: number = 10,
    sortBy: string = 'id',
    sortDir: string = 'asc'
  ): Observable<PagedResponse<MetroRecordResponse>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sortBy', sortBy)
      .set('sortDir', sortDir);

    if (recordName && recordName.trim()) {
      params = params.set('recordName', recordName.trim());
    }

    if (stationCode && stationCode.trim()) {
      params = params.set('stationCode', stationCode.trim());
    }

    return this.http.get<PagedResponse<MetroRecordResponse>>(this.API_URL, { params });
  }

  getRecordById(id: number): Observable<MetroRecordResponse> {
    return this.http.get<MetroRecordResponse>(`${this.API_URL}/${id}`);
  }

  createRecord(request: CreateRecordRequest): Observable<MetroRecordResponse> {
    return this.http.post<MetroRecordResponse>(this.API_URL, request);
  }

  updateRecord(id: number, request: UpdateRecordRequest): Observable<MetroRecordResponse> {
    return this.http.put<MetroRecordResponse>(`${this.API_URL}/${id}`, request);
  }

  deleteRecord(id: number): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${id}`);
  }
}
