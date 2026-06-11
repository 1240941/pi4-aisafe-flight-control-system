#ifndef SIM_CONFIG_H
#define SIM_CONFIG_H

// Byte que o pai envia no pipe de sincronizacao para autorizar o proximo passo de tempo
#define SIM_SYNC_TICK_BYTE ((unsigned char)1)
// Espera activa apos cada linha [live]
#define SIM_LIVE_SPIN_ITERATIONS 15000000UL

// Fallback dt (s) se TAS for invalido; passos normais usam distancia_percorrida / TAS
#define SIMULATION_STEP_DT_SECONDS 2.0
#define PHYSICS_MIN_STEP_DT_S 0.05
#define PHYSICS_MAX_STEP_DT_S 600.0

// Separacao minima (estilo rota simplificado); todos os limiares em metros
#define SAFETY_HORIZONTAL_SEP_M 9260.0 // separacao horizontal (m)
#define SAFETY_VERTICAL_SEP_M   304.8  // separacao vertical minima (m)
// So comparar amostras cujo tempo simulado difere no maximo isto (s)
#define SAFETY_MAX_TIME_ALIGN_S 120.0
// Horizonte de extrapolacao linear para avisos de conflito previsto (s)
#define SAFETY_PREDICT_HORIZON_S 30.0
// Terminar todos os voos quando o total de eventos de seguranca atinge este valor (US102)
#define SAFETY_VIOLATION_TERMINATE_THRESHOLD 10u
// Buffer estatico de mensagens de detalhe (linhas x caracteres por linha)
#define SAFETY_MAX_DETAIL_LINES 40
#define SAFETY_DETAIL_LINE_CHARS 256
// Registos estruturados para o relatorio final US109
#define SAFETY_MAX_STORED_EVENTS 256
// Ficheiro de relatorio gerado apos a simulacao
#define SIM_REPORT_FILENAME "simulation_report.txt"

// US110: servico meteorologico TCP (US044) e vento por defeito
#define WEATHER_TCP_HOST_DEFAULT "127.0.0.1"
#define WEATHER_TCP_PORT_DEFAULT "10100"
#define WEATHER_AREA_DEFAULT "PT_NORTH"
#define WEATHER_CONSULT_DAY_DEFAULT "2026-06-01"
#define WEATHER_WIND_SPEED_DEFAULT_MPS 8.0
#define WEATHER_WIND_DIRECTION_DEFAULT_DEG 270.0

#endif