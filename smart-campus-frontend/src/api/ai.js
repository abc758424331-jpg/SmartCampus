import request from '@/utils/request'

export function sendChat(query, userId = 1) {
    return request({
        url: '/ai/chat/send',
        method: 'post',
        params: { query, userId },
        timeout: 300000 // Force 5 min timeout for this specific call
    })
}

export function getChatHistory(userId = 1) {
    return request({
        url: '/ai/chat/history',
        method: 'get',
        params: { userId }
    })
}
