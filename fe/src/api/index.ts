import request from '../utils/request'

// ===== 用户相关 =====
export const login = (data: any) => request.post('/users/login', data)
export const register = (data: any) => request.post('/users/register', data)
export const getAllUsers = () => request.get('/users')
export const updateUser = (id: number, data: any) => request.put(`/users/${id}`, data)
export const deleteUser = (id: number) => request.delete(`/users/${id}`)

// ===== 煤矿信息 =====
export const getAllCoalMines = () => request.get('/coal-mines')
export const getCoalMineById = (id: number) => request.get(`/coal-mines/${id}`)
export const createCoalMine = (data: any) => request.post('/coal-mines', data)
export const updateCoalMine = (id: number, data: any) => request.put(`/coal-mines/${id}`, data)
export const deleteCoalMine = (id: number) => request.delete(`/coal-mines/${id}`)

// ===== 事故信息 =====
export const getAllAccidents = () => request.get('/accidents')
export const getAccidentById = (id: number) => request.get(`/accidents/${id}`)
export const createAccident = (data: any) => request.post('/accidents', data)
export const updateAccident = (id: number, data: any) => request.put(`/accidents/${id}`, data)
export const deleteAccident = (id: number) => request.delete(`/accidents/${id}`)

// ===== 监测数据 =====
export const getAllMonitoringData = () => request.get('/monitoring-data')
export const getMonitoringDataById = (id: number) => request.get(`/monitoring-data/${id}`)
export const getMonitoringDataByCoalMine = (coalMineId: number, pageNum = 1, pageSize = 10) =>
  request.get(`/monitoring-data/coal-mine/${coalMineId}?pageNum=${pageNum}&pageSize=${pageSize}`)
export const getRecentMonitoringData = (coalMineId: number, limit = 10) =>
  request.get(`/monitoring-data/recent/${coalMineId}?limit=${limit}`)
export const getMonitoringDataByTimeRange = (coalMineId: number, startTime: string, endTime: string) =>
  request.get(`/monitoring-data/time-range/${coalMineId}?startTime=${startTime}&endTime=${endTime}`)
export const createMonitoringData = (data: any) => request.post('/monitoring-data', data)
export const updateMonitoringData = (id: number, data: any) => request.put(`/monitoring-data/${id}`, data)
export const deleteMonitoringData = (id: number) => request.delete(`/monitoring-data/${id}`)
// 数据导入与模型训练
export const importCsvData = (formData: FormData) =>
  request.post('/monitoring-data/import-csv', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
export const trainModel = () => request.post('/monitoring-data/train-model')
export const getModelStatus = () => request.get('/monitoring-data/model-status')
export const toggleDataMode = (dbMode: boolean) =>
  request.post(`/monitoring-data/toggle-mode?dbMode=${dbMode}`)

// ===== 人员信息 =====
export const getAllPersonnel = () => request.get('/personnel')
export const createPersonnel = (data: any) => request.post('/personnel', data)
export const updatePersonnel = (id: number, data: any) => request.put(`/personnel/${id}`, data)
export const deletePersonnel = (id: number) => request.delete(`/personnel/${id}`)

// ===== 安全检查 =====
export const getAllSafetyInspections = () => request.get('/safety-inspections')
export const createSafetyInspection = (data: any) => request.post('/safety-inspections', data)
export const updateSafetyInspection = (id: number, data: any) => request.put(`/safety-inspections/${id}`, data)
export const deleteSafetyInspection = (id: number) => request.delete(`/safety-inspections/${id}`)

// ===== 统计数据 =====
export const getDashboardStats = () => request.get('/statistics/dashboard')
export const getAccidentTypeStats = () => request.get('/statistics/accident-type')
export const getAccidentSeverityStats = () => request.get('/statistics/accident-severity')
export const getMonthlyAccidentStats = () => request.get('/statistics/monthly-accidents')

// ===== 算法评估 =====
export const runEvaluation = (normalHours = 72, anomalyEvents = 8) =>
  request.post(`/evaluation/run?normalHours=${normalHours}&anomalyEvents=${anomalyEvents}`)
export const getEvaluationHistory = () => request.get('/evaluation/history')
export const getLatestEvaluation = () => request.get('/evaluation/latest')
