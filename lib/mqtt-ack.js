const mqtt = require('mqtt');
// const dayjs = require('dayjs');
const { timestamp, uuidv7 } = require('./util');

const clients = {};

/*
    EXAMPLE for the publishing-with-ack:
    const mqack = getClient('mqtt://localhost');
    const res = await mqack.publishWithAck('SPDS/user-action/1/100',{
        type: "fsm",
        name: "SESSION_OPEN"
    });
*/
class MqttClient {
    #client;
    #subscriptions;
    #topicRegexPatterns;

    constructor(brokerUrl) {
        this.#client = mqtt.connect(brokerUrl);
        this.#subscriptions = new Map();
        this.#topicRegexPatterns = new Map();

        this.#client.subscribe('ack/#');
        
        this.#client.on('message', (topic, message) => {
            try {
                const jj = JSON.parse(message.toString('utf8'));
                // const handlers = this.#subscriptions.get(topic) || [];
                const handlers = this.#findHandlersForTopic(topic);
                // console.log(`[mqtt-message] type=${typeof message} ******************`);
                // handlers.forEach(handler => handler(topic, jj));
                handlers?.forEach(handler => {
                    try {
                        handler(topic, jj);
                    } catch(err) {
                        console.log(`[mqtt-message] ERROR on handler(${topic}), ${err?.message ?? err} ******************`);
                    }
                });
            } catch(err) {
                //console.log(`topic=${topic}, message=${message}`);
                console.log(`[MqttClient]@message, ERROR: ${err?.message ?? err}`);
            }
        });
    }

    #findHandlersForTopic(topic) {
        if(topic.startsWith('ack')) return this.#subscriptions.get(topic);
        for (const pattern of this.#subscriptions.keys()) {
            if(pattern.startsWith('ack')) continue;
            const regexPattern = this.#topicRegexPatterns[pattern] || new RegExp('^' + pattern
                .replace(/([.+^${}()|[\]\\])/g, '\\$1') // Escape regex special characters
                .replace(/\/\+/g, '/[^/]+') // Replace '+' with regex for single level
                .replace(/\/#/g, '(/.*)?') + '$'); // Replace '#' with regex for multi-level
            if(!this.#topicRegexPatterns[pattern]) this.#topicRegexPatterns[pattern] = regexPattern;
            if (regexPattern.test(topic)) {
                return this.#subscriptions.get(pattern);
            }
        }
        return [];
    }

    /* jj should be JSON !! */
    publish(topic, jj, options) {
        return new Promise((resolve, reject) => {
            if(!jj.uuid) jj.uuid = uuidv7();
            // jj.timestamp = dayjs().format('YYYY-MM-DD HH:mm:ss.SSS');
            jj.timestamp = timestamp();
            console.log(`[puslish] topic=${topic}, jj=${JSON.stringify(jj)}`);
            this.#client.publish(topic, JSON.stringify(jj), options, (err) => {
                if (err) reject(err);
                else resolve();
            });
        });
    }

    subscribe(topic, options) {
        return new Promise((resolve, reject) => {
            this.#client.subscribe(topic, options, (err) => {
                if (err) reject(err);
                else resolve();
            });
        });
    }

    addTopicHandler(topic, handler) {
        if (!this.#subscriptions.has(topic)) {
            this.#subscriptions.set(topic, []);
        }
        this.#subscriptions.get(topic).push(handler);
    }

    removeTopicHandler(topic, handler) {
        const handlers = this.#subscriptions.get(topic);
        if (handlers) {
            const index = handlers.indexOf(handler);
            if (index !== -1) {
                handlers.splice(index, 1);
            }
        }
    }

    publishWithAck(requestTopic, jj, timeout = 5000) {
        const { promise, resolve, reject } = Promise.withResolvers();
        jj.uuid = uuidv7();
        jj.ack = true;
        jj.ackTimeout = timeout;
        const ackTopic = `ack/${jj.uuid}`;

        const handler = (topic, jj) => {
            clearTimeout(timer);
            this.removeTopicHandler(ackTopic, handler);
            resolve(jj);
        };

        this.addTopicHandler(ackTopic, handler);

        const timer = setTimeout(() => {
            this.removeTopicHandler(ackTopic, handler);
            reject(new Error('Timeout: No acknowledgment received within the specified time.'));
        }, timeout);

        Promise.all([
            this.publish(requestTopic, jj, { qos: 1 }),
            this.subscribe(ackTopic, { qos: 1 })
        ]).catch(err => {
            clearTimeout(timer);
            this.removeTopicHandler(ackTopic, handler);
            reject(err);
        });

        return promise;
    }
}

function getClient(url) {
    if(clients[url]) return clients[url];
    try {
        const tt = new MqttClient(url);
        clients[url] = tt;
    } catch(err) {
        console.log(`[mqtt-ack:getClient] ERROR: ${err?.message ?? err}`);
    }
    return clients[url];
}

module.exports = getClient;
