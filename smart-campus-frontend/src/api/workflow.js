import request from '@/utils/request'

export function listRequests(params) {
    return request({
        url: '/workflow/request/list',
        method: 'get',
        params
    })
}

export function auditRequest(data) {
    return request({
        url: '/workflow/audit/audit',
        method: 'post',
        data
    })
}

export function submitRequest(data) {
    return request({
        url: '/workflow/request/submit',
        method: 'post',
        data
    })
}
