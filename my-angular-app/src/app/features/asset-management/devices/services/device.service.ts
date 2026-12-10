import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiMessageResponse } from '../../../../core/models/api-message-response.model';
import { DeviceResponse } from '../models/device-response.model';
import { DeviceCreateRequest } from '../models/device-create-request.model';
import { DeviceUpdateRequest } from '../models/device-update-request.model';

@Injectable({
  providedIn: 'root'
})
export class DeviceService {
  private readonly apiUrl = '/api/devices';

  constructor(private http: HttpClient) {}

  getAllDevices(): Observable<DeviceResponse[]> {
    return this.http.get<DeviceResponse[]>(this.apiUrl, { withCredentials: true });
  }

  getArchivedDevices(): Observable<DeviceResponse[]> {
    return this.http.get<DeviceResponse[]>(`${this.apiUrl}/archived`, { withCredentials: true });
  }

  getAllDevicesIncludingArchived(): Observable<DeviceResponse[]> {
    return this.http.get<DeviceResponse[]>(`${this.apiUrl}/all`, { withCredentials: true });
  }

  createDevice(request: DeviceCreateRequest): Observable<DeviceResponse> {
    return this.http.post<DeviceResponse>(this.apiUrl, request, { withCredentials: true });
  }

  updateDevice(id: number, request: DeviceUpdateRequest): Observable<DeviceResponse> {
    return this.http.put<DeviceResponse>(`${this.apiUrl}/${id}`, request, { withCredentials: true });
  }

  archiveDevice(id: number): Observable<ApiMessageResponse> {
    return this.http.delete<ApiMessageResponse>(`${this.apiUrl}/${id}`, { withCredentials: true });
  }

  restoreDevice(id: number): Observable<ApiMessageResponse> {
    return this.http.put<ApiMessageResponse>(`${this.apiUrl}/${id}/restore`, {}, { withCredentials: true });
  }

  permanentlyDeleteDevice(id: number): Observable<ApiMessageResponse> {
    return this.http.delete<ApiMessageResponse>(`${this.apiUrl}/${id}/permanent`, { withCredentials: true });
  }
}
