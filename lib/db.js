"use strict";
var util = require('util');
var Knex       = require('knex');
var config     = require(__dirname+'/../config/config.js');

var knex = Knex(config.knex);

exports.knex      = knex;
