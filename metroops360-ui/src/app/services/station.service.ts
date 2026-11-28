import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { StationResponse } from '../models/station.model';

@Injectable({
  providedIn: 'root'
})
export class StationService {
  private readonly http = inject(HttpClient);
  private readonly API_URL = 'http://localhost:8080/api/stations';

  getAllStations(): Observable<StationResponse[]> {
    return this.http.get<StationResponse[]>(this.API_URL);
  }
}
