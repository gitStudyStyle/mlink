/* EXAMPLE:
    > const { uuidv7, timeFromUuidv7 } = require('./lib/uuid-v7')
    > const t1 = uuidv7()
        '01912b93-3368-4iak-qotj-dued'
    > timeFromUuidv7(t1)
        2024-08-07T06:42:32.936Z
*/
const { timeFormat } = require('./util');

function generateTimeOrderedUUID() {
    const timestamp = new Date().getTime(); // 현재 시간을 밀리초로 가져옴
    const randomPart = Math.random().toString(36).substring(2, 15); // 랜덤 문자열 생성
    
    // 타임스탬프를 16진수로 변환하고 패딩
    const timestampHex = timestamp.toString(16).padStart(12, '0');
    
    // UUID 형식으로 조합
    return `${timestampHex.substr(0, 8)}-${timestampHex.substr(8, 4)}-4${randomPart.substr(0, 3)}-${randomPart.substr(3, 4)}-${randomPart.substr(7, 12)}`;
}

function extractTimestampFromUUIDv7(uuid) {
    // UUID에서 처음 48비트(12자리 16진수)를 추출
    const timestampHex = uuid.replace(/-/g, '').slice(0, 12);
    
    // 16진수를 10진수로 변환
    const timestampDec = parseInt(timestampHex, 16);
    
    // UUID v7의 타임스탬프는 Unix 시간의 밀리초 단위이므로 
    // JavaScript Date 객체로 변환
    // return new Date(timestampDec);
    return timeFormat(new Date(timestampDec),true);
}

module.exports = {
    uuidv7: generateTimeOrderedUUID,
    timeFromUuidv7: extractTimestampFromUUIDv7
}