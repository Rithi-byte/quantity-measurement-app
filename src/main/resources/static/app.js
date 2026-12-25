const API = '/api/v1/quantities';
const HISTORY_LIMIT = 50;

// unit name in the API: [one, many] as shown on the page
const TYPES = {
    LengthUnit: {
        label: 'Length',
        units: {
            FEET: ['foot', 'feet'],
            INCHES: ['inch', 'inches'],
            YARDS: ['yard', 'yards'],
            CENTIMETERS: ['centimeter', 'centimeters']
        }
    },
    WeightUnit: {
        label: 'Weight',
        units: {
            KILOGRAM: ['kilogram', 'kilograms'],
            GRAM: ['gram', 'grams'],
            POUND: ['pound', 'pounds']
        }
    },
    VolumeUnit: {
        label: 'Volume',
        units: {
            LITRE: ['litre', 'litres'],
            MILLILITRE: ['millilitre', 'millilitres'],
            GALLON: ['gallon', 'gallons']
        }
    },
    TemperatureUnit: {
        label: 'Temperature',
        units: {
            CELSIUS: ['°C', '°C'],
            FAHRENHEIT: ['°F', '°F'],
            KELVIN: ['K', 'K']
        }
    }
};

const OPERATIONS = {
    compare: {label: 'Compare', sign: '='},
    convert: {label: 'Convert', sign: '→'},
    add: {label: 'Add', sign: '+', arithmetic: true, hasTarget: true},
    subtract: {label: 'Subtract', sign: '−', arithmetic: true, hasTarget: true},
    divide: {label: 'Divide', sign: '÷', arithmetic: true}
};

let type = 'LengthUnit';
let operation = 'compare';

// ---- showing quantities as text

// hides tiny decimal errors such as 11.999999999999998
function showNumber(value) {
    return String(Number(value.toPrecision(10)));
}

function showQuantity(value, unit, measurementType) {
    const names = TYPES[measurementType].units[unit];
    return showNumber(value) + ' ' + names[value === 1 ? 0 : 1];
}

function showWorking(record) {
    const first = showQuantity(record.thisValue, record.thisUnit, record.thisMeasurementType);
    if (record.operation === 'convert') {
        return first + ' in ' + TYPES[record.thatMeasurementType].units[record.thatUnit][1];
    }
    const second = showQuantity(record.thatValue, record.thatUnit, record.thatMeasurementType);
    // "1 foot = 2 inches" would look wrong next to "Not equal"
    const sign = record.operation === 'compare' ? 'and' : OPERATIONS[record.operation].sign;
    return first + ' ' + sign + ' ' + second;
}

function showAnswer(record) {
    if (record.error) {
        return record.errorMessage;
    }
    if (record.operation === 'compare') {
        return record.resultString === 'true' ? 'Equal' : 'Not equal';
    }
    if (record.resultUnit) {
        return showQuantity(record.resultValue, record.resultUnit, record.resultMeasurementType);
    }
    return showNumber(record.resultValue);
}

function showResult(working, answer, failed) {
    byId('working').textContent = working;
    byId('answer').textContent = answer;
    byId('result').classList.toggle('failed', failed);
}

// ---- talking to the server

async function request(path, options) {
    try {
        return await send(path, options);
    } catch (e) {
        if (e.status === 401) {
            location.replace('login.html?message=expired');
        }
        throw e;
    }
}

async function showUser() {
    const user = await request('/api/v1/auth/me');
    byId('userName').textContent = user.name;
    byId('userName').title = user.email;
}

async function logOut() {
    try {
        await request('/logout', {method: 'POST'});
        location.replace('login.html?message=loggedOut');
    } catch (e) {
        showResult('', e.message, true);
    }
}

async function calculate(event) {
    event.preventDefault();
    const thisValue = byId('thisValue').valueAsNumber;
    // converting needs only the unit of the second quantity
    const thatValue = operation === 'convert' ? 0 : byId('thatValue').valueAsNumber;
    if (Number.isNaN(thisValue) || Number.isNaN(thatValue)) {
        showResult('', 'Enter a number for each quantity.', true);
        return;
    }

    const input = {
        thisQuantityDTO: {value: thisValue, unit: byId('thisUnit').value, measurementType: type},
        thatQuantityDTO: {value: thatValue, unit: byId('thatUnit').value, measurementType: type}
    };
    const target = OPERATIONS[operation].hasTarget ? '?targetUnit=' + byId('targetUnit').value : '';

    byId('submit').disabled = true;
    try {
        const record = await request(API + '/' + operation + target, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(input)
        });
        showResult(showWorking(record), showAnswer(record), false);
    } catch (e) {
        showResult('', e.message, true);
    } finally {
        byId('submit').disabled = false;
    }
    loadHistory();
}

let latestLoad = 0;

async function loadHistory() {
    const load = ++latestLoad;
    let records = [];
    let note = '';
    try {
        records = await request(API + '/history/' + byId('filter').value);
        if (records.length === 0) {
            note = 'Nothing here yet.';
        } else if (records.length > HISTORY_LIMIT) {
            note = 'Showing the latest ' + HISTORY_LIMIT + ' of ' + records.length + '.';
        }
    } catch (e) {
        note = e.message;
    }
    // a newer request has started, so this answer is out of date
    if (load !== latestLoad) {
        return;
    }
    byId('records').replaceChildren(...records.slice(-HISTORY_LIMIT).reverse().map(toListItem));
    byId('historyNote').textContent = note;
}

function toListItem(record) {
    const item = document.createElement('li');
    const working = document.createElement('span');
    const answer = document.createElement('strong');
    working.textContent = showWorking(record);
    answer.textContent = showAnswer(record);
    item.classList.toggle('failed', record.error);
    item.append(working, answer);
    return item;
}

// ---- building and updating the form

function addButtons(parent, choices, choose) {
    for (const [name, choice] of Object.entries(choices)) {
        const button = document.createElement('button');
        button.type = 'button';
        button.dataset.name = name;
        button.textContent = choice.label;
        button.addEventListener('click', () => choose(name));
        parent.append(button);
    }
}

function fillUnits(select, chosen) {
    const units = Object.entries(TYPES[type].units);
    select.replaceChildren(...units.map(([name, names]) => new Option(names[1], name)));
    select.selectedIndex = chosen;
}

function chooseType(name) {
    type = name;
    if (type === 'TemperatureUnit' && OPERATIONS[operation].arithmetic) {
        operation = 'compare';
    }
    fillUnits(byId('thisUnit'), 0);
    fillUnits(byId('thatUnit'), 1);
    fillUnits(byId('targetUnit'), 0);
    byId('filter').value = 'type/' + type;
    update();
    loadHistory();
}

function chooseOperation(name) {
    operation = name;
    update();
}

function update() {
    const noArithmetic = type === 'TemperatureUnit';
    for (const button of byId('types').children) {
        button.setAttribute('aria-pressed', button.dataset.name === type);
    }
    for (const button of byId('operations').children) {
        button.setAttribute('aria-pressed', button.dataset.name === operation);
        button.disabled = noArithmetic && Boolean(OPERATIONS[button.dataset.name].arithmetic);
    }
    const converting = operation === 'convert';
    byId('note').hidden = !noArithmetic;
    byId('thatValue').hidden = converting;
    byId('thatLabel').textContent = converting ? 'Convert to' : 'Second quantity';
    byId('thatLabel').htmlFor = converting ? 'thatUnit' : 'thatValue';
    byId('targetField').hidden = !OPERATIONS[operation].hasTarget;
    byId('sign').textContent = OPERATIONS[operation].sign;
    byId('submit').textContent = OPERATIONS[operation].label;
}

addButtons(byId('types'), TYPES, chooseType);
addButtons(byId('operations'), OPERATIONS, chooseOperation);
byId('calculator').addEventListener('submit', calculate);
byId('filter').addEventListener('change', loadHistory);
byId('logout').addEventListener('click', logOut);
chooseType(type);
showUser().catch(() => {});
