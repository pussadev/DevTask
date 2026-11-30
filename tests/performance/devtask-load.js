import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate } from 'k6/metrics';

const erros5xx = new Rate('erros_5xx');

const endpoints = [
    '/api/usuarios/me',
    '/api/metas',
    '/api/tarefas',
    '/api/tarefas/fila',
];

const thresholds = {
    http_req_duration: ['p(95)<=500'],
    http_req_failed: ['rate<0.01'],
    checks: ['rate>0.99'],
    erros_5xx: ['rate==0'],
};

for (const endpoint of endpoints) {
    thresholds[`http_req_duration{endpoint:${endpoint}}`] = [
        'p(95)<=500',
    ];
}

export const options = {
    vus: Number(__ENV.DEVTASK_VUS || 1),
    duration: __ENV.DEVTASK_DURATION || '30s',

    summaryTrendStats: [
        'avg',
        'min',
        'med',
        'max',
        'p(90)',
        'p(95)',
        'p(99)',
    ],

    thresholds,
};

export default function () {
    const headers = {
        Authorization: `Bearer ${__ENV.DEVTASK_TOKEN}`,
        Accept: 'application/json',
    };

    for (const endpoint of endpoints) {
        const resposta = http.get(
            'http://backend:8080' + endpoint,
            {
                headers,
                timeout: '15s',
                tags: {
                    endpoint,
                    name: endpoint,
                },
            }
        );

        check(resposta, {
            [`${endpoint} retorna 200`]:
                (r) => r.status === 200,
        });

        erros5xx.add(
            resposta.status >= 500 &&
            resposta.status < 600
        );
    }

    sleep(1);
}
