module.exports = {
  ssl: {
    certFile: '/home/aicc/etc/ssl/cacert.pem',
    keyFile:  '/home/aicc/etc/ssl/privkey.pem'
  },
  hosts: {
    pbx     :'localhost'
  },
  mysql: {
    host    :'db0',
    port    : 3306,
    user    : 'xhub',
    password: 'xhub666666',
    database:'xhub',
    connectionLimit:20,      //The maximum number of connections to create at once (Default: 10)
    acquireTimeout: 5000,    //The milliseconds before a timeout occurs during the connection acquisition.(Default: 10000)
    waitForConnections:true  //If true, the pool will queue the connection request and call it when one becomes available.
                             //If false, the pool will immediately call back with an error. (Default: true)
  },
  mysqlPool: {
    //REFER:: https://github.com/felixge/node-mysql/
      host    :'db0',
      port : 3306,
      user : 'xhub',
      password : 'xhub666666',
      database:'xhub',
      connectionLimit:20,      //The maximum number of connections to create at once (Default: 10)
      acquireTimeout: 5000,    //The milliseconds before a timeout occurs during the connection acquisition.(Default: 10000)
      waitForConnections:true  //If true, the pool will queue the connection request and call it when one becomes available.
                               //If false, the pool will immediately call back with an error. (Default: true)
  },
  knex: {
    client: 'mysql2',
    connection: {
      host     : 'db0',
      user     : 'xhub',
      password : 'xhub666666',
      database : 'xhub',
      charset  : 'utf8'
    },
    acquireConnectionTimeout: 60000
  },
  mobile: {
    mqtt: 'mqtt://localhost',
    ami: 'http://localhost:5001/ami',
    api: "http://211.47.160.108:3332/api/v1/call/userEvent",
    // api: "http://211.47.160.249:9090/API/mobilecrm.jsp",
    httpPort: 7012,
    httpsPort: 9012,
    cacert: "/home/aicc/etc/ssl/cacert.pem",
    privkey: "/home/aicc/etc/ssl/privkey.pem"
  }
};
