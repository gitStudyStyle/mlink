import { Injectable } from "@nestjs/common"
import { ConfigService } from "@nestjs/config"
import { DbserviceService } from "./dbservice"

@Injectable()
export class CommonUtil{
    constructor(
        private readonly configService:ConfigService,
        private readonly dbService: DbserviceService
    ){}

    async fillTemplate(template,variables: string[]){
        const _template = await this.configService.get(`message.${template}`)
        return _template.replace(/{{(\d+)}}/g, (_, index) => {
            const i = parseInt(index, 10)
            return variables[i] ?? ''
        })
    }

    async regExp(data,type){
        const email = /^[0-9a-zA-Z]([-_\.]?[0-9a-zA-Z])*@[0-9a-zA-Z]([-_\.]?[0-9a-zA-Z])*\.[a-zA-Z]{2,3}$/i
        const telNum = /^(070|02|0[3-9]{1}[0-9]{1})[0-9]{3,4}[0-9]{4}$/
        const phoneNum = /^01([0|1|6|7|8|9])-?([0-9]{3,4})-?([0-9]{4})$/
        const number = /[0-9]/g
        let result = true 
        switch(type){
            case'email':
                result = email.test(data)
                break
            case 'telNum':
                result = telNum.test(data)
                break
            case 'phone':
                result = phoneNum.test(data)
                break
            case 'number':
                result = number.test(data)
                break
            default:
                break
        }
        return result
    }

    async setDateFormat(type,fmt,date?){
        let conversion:any
        if(type == 'string'){
            const newDate = (!date) ? new Date() : date
            const regExpNum = /[^0-9]/g
            const regDashYYmmddHHmmss= /^(\d{4})(\d{2})(\d{2})(\d{2})(\d{2})(\d{2})$/
            const regYyyyMMdd =/^(\d{4})(\d{2})(\d{2})$/
            if(fmt == 'yyyyMMddHHmmss'){
                conversion = new Date(newDate.getTime() - (newDate.getTimezoneOffset()*60000)).toISOString()
                conversion = conversion.replace(regExpNum,'').substring(0,14)
            }else if(fmt =='yyyy-MM-dd HH:mm:ss'){
                conversion = new Date(newDate.getTime() - (newDate.getTimezoneOffset()*60000)).toISOString()
                conversion = conversion.replace(regExpNum,'').substring(0,14)
                conversion = conversion.replace(regDashYYmmddHHmmss,'$1-$2-$3 $4:$5:$6')
            }else if(fmt == 'yyyyMMdd'){
                 conversion = newDate.toLocaleString('ko-KR', { year: 'numeric', month: '2-digit', day: '2-digit' }).replace(/[-.]/g, '')
                 conversion = conversion.replace(/\s/g,'')
            }
        }else if(type =='date'){
            const newDate = (!date) ? new Date() : date
            if(fmt == 'yyyyMMddHHmmss'){
                //console.log(`date ==>${date}`)
                const pattern = '$1-$2-$3 $4:$5:$6'
                const regExp = /^(\d{4})(\d\d)(\d\d)(\d\d)(\d\d)(\d\d)$/
                conversion = new Date(newDate.replace(regExp,pattern))
            }
        }
        return conversion
    }

    static checkMimeType(m: string) {
    console.info('mimetype==>', m);

    let flag = true;
    let type: string;

    // 이미지
    if (/^image\/(jpg|jpeg|png)$/i.test(m)) {
        type = 'IMAGE';
    }
    // 엑셀
    else if (/^application\/(vnd\.openxmlformats-officedocument\.spreadsheetml\.sheet|csv)$/i.test(m)) {
        type = 'EXCEL';
    }
    // PDF
    else if (/^application\/pdf$/i.test(m)) {
        type = 'PDF';
    }
    // 비디오
    else if (/^video\//i.test(m)) {
        type = 'VIDEO';
    }
    // PPT
    else if (/^application\/vnd\.ms-powerpoint$/i.test(m)) {
        type = 'PPT';
    }
    // 오디오
    else if (/^audio\/(wav|x-wav|mpeg|mp4|mp4a|m4a)$/i.test(m)) {
        type = 'AUDIO';
    }
    // 매칭 없음
    else {
        type = 'NOMATCH';
        flag = false;
    }

    return { flag, type };
}
    async excuteProcedure(name, params){
        const outParams = params.filter(param => typeof param === 'string' && param.startsWith('@'))
        const inParams = params.filter(param => !(typeof param === 'string' && param.startsWith('@')))
        const bindValues = inParams.map(p => p === undefined ? null : p)
        const placeholders = params.map(p => (typeof p === 'string' && p.startsWith('@')) ? p : '?').join(',\n    ')
        const query = `CALL ${name}(\n    ${placeholders}\n)`
        const cbq = outParams.length > 0 ? `SELECT ${outParams.join(', ')}` : ''
        return await this.dbService.excuteProcedure(query, bindValues, cbq)
    }
    async excuteProcedureOracle(name,params){
        const binds: any = {};
        const bindKeys: string[] = [];

        let index = 1;

        for (const param of params) {
            if (typeof param === 'string' && param.startsWith('@')) {
                // OUT 파라미터
                const key = param.replace('@', '');
                binds[key] = { dir: 3003 /* oracledb.BIND_OUT */, type: 2001 /* STRING */ };
                bindKeys.push(`:${key}`);
            } else {
                const key = `in${index++}`;
                binds[key] = param === undefined ? null : param;
                bindKeys.push(`:${key}`);
            }
        }

        const plsql = `
            BEGIN
                ${name}(${bindKeys.join(', ')});
            END;
        `;

        return await this.dbService.excuteQueryOracle(plsql, binds);

        
    }
    // async executeQuery(table: string,type: 'select' | 'update' | 'delete' | 'truncate' | 'drop'|'insert',whereParams?: [string, any][],setFields?: string[],setValues?: any[]) {
    async executeQuery(params) {
        const {table,type,whereParams,setFields,setValues} = params
        let query = ''
        let where = ''
        let values: any[] = []
        console.info(`table=>`,table)
        console.info(`type=>`,type)
        console.info(`whereParams=>`,JSON.stringify(whereParams))
        console.info(`setFields=>`,JSON.stringify(setFields))
        console.info(`setValues=>`,JSON.stringify(setValues))
        if (whereParams && whereParams.length > 0 && ['select', 'update', 'delete'].includes(type)) {
            where = 'WHERE ' + whereParams.map(([key]) => `${key} = ?`).join(' AND ')
        }

        switch (type) {
            case 'select': {
                const columns = (setFields && setFields.length > 0) ? setFields.join(', ') : '*'
                values = whereParams?.map(([, value]) => value) || []
                query = `SELECT ${columns} FROM ${table} ${where}`
                break
            }
            case 'insert':{
                if (!setFields || setFields.length === 0 || !setValues || setFields.length !== setValues.length) {
                    throw new Error(await this.fillTemplate('fail', [`${table} ${type} 필드 불일치`]));
                }
                const placeholders = setFields.map(() => '?').join(', ');
                query = `INSERT INTO ${table} (${setFields.join(', ')}) VALUES (${placeholders})`;
                values = [...setValues];
                break;
            }

            case 'update': {
                if (!setFields || setFields.length === 0 || !setValues || setFields.length !== setValues.length) {
                    throw new Error(await this.fillTemplate('fail', [`${table} ${type} 필드 불일치`]))
                }
                const setClause = setFields.map(col => `${col} = ?`).join(', ')
                const whereValues = whereParams?.map(([, value]) => value) || []
                values = [...setValues, ...whereValues]
                query = `UPDATE ${table} SET ${setClause} ${where}`
                break
            }

            case 'delete': {
                if (!where) throw new Error(await this.fillTemplate('fail', [`${table} ${type}`]))
                values = whereParams?.map(([, value]) => value) || []
                query = `DELETE FROM ${table} ${where}`
                break
            }

            case 'truncate': {
                query = `TRUNCATE TABLE ${table}`
                break
            }

            case 'drop': {
                query = `DROP TABLE ${table}`
                break
            }

            default:
                throw new Error(await this.fillTemplate('notSupported', [`${table} ${type}`]))
        }

        return await this.dbService.excuteQuery(query, values)
    }



}