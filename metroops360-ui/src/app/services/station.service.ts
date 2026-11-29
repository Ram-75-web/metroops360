import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { StationResponse } from '../models/station.model';
import { API_BASE_URL } from '../config/api.config';

@Injectable({
  providedIn: 'root'
})
export class StationService {
  private readonly http = inject(HttpClient);
  private readonly API_URL = `${API_BASE_URL}/stations`;
  
  getAllStations(): Observable<StationResponse[]> {
    return this.http.get<StationResponse[]>(this.API_URL);
  }
}
