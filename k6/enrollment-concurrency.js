import http from 'k6/http';
import exec from 'k6/execution';
import { check, sleep } from 'k6';
import { Counter } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost';
const CLASS_CAPACITY = Number(__ENV.CLASS_CAPACITY || 10);
const CLASSMATE_COUNT = Number(__ENV.CLASSMATE_COUNT || 50);

export const options = {
  scenarios: {
    concurrent_enrollment: {
      executor: 'shared-iterations',
      vus: CLASSMATE_COUNT,
      iterations: CLASSMATE_COUNT,
      maxDuration: '30s',
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.05'],
  },
};

const enrolledCounter = new Counter('enrolled_count');
const waitlistedCounter = new Counter('waitlisted_count');
const unexpectedCounter = new Counter('unexpected_count');

export function setup() {
  const suffix = `${Date.now()}-${Math.floor(Math.random() * 100000)}`;
  const createrEmail = `creater-${suffix}@test.com`;

  createCreater(createrEmail);
  const createrToken = login(createrEmail);

  const classId = createClass(createrToken, CLASS_CAPACITY, suffix);
  openClass(createrToken, classId);

  const classmateTokens = [];
  for (let i = 0; i < CLASSMATE_COUNT; i += 1) {
    const email = `classmate-${suffix}-${i}@test.com`;
    createClassmate(email, i);
    classmateTokens.push(login(email));
  }

  return { classId, classmateTokens };
}

export default function (data) {
  const index = exec.scenario.iterationInTest;
  const token = data.classmateTokens[index % data.classmateTokens.length];

  const response = http.post(`${BASE_URL}/enrollment/classes/${data.classId}`, null, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  const ok = check(response, {
    'enrollment request returns 201': (res) => res.status === 201,
  });

  if (!ok) {
    unexpectedCounter.add(1);
    return;
  }

  const body = response.json();
  if (body.status === 'ENROLLED') {
    enrolledCounter.add(1);
  } else if (body.status === 'WAITLISTED') {
    waitlistedCounter.add(1);
  } else {
    unexpectedCounter.add(1);
  }

  sleep(0.1);
}

export function handleSummary(data) {
  const enrolled = data.metrics.enrolled_count?.values?.count || 0;
  const waitlisted = data.metrics.waitlisted_count?.values?.count || 0;
  const unexpected = data.metrics.unexpected_count?.values?.count || 0;

  return {
    stdout:
      `\nEnrollment concurrency result\n` +
      `- capacity: ${CLASS_CAPACITY}\n` +
      `- classmates: ${CLASSMATE_COUNT}\n` +
      `- enrolled: ${enrolled}\n` +
      `- waitlisted: ${waitlisted}\n` +
      `- unexpected: ${unexpected}\n\n` +
      `Expected: enrolled <= capacity, waitlisted ~= classmates - enrolled.\n`,
  };
}

function createCreater(email) {
  const response = http.post(
    `${BASE_URL}/creaters`,
    JSON.stringify({
      name: 'Test Creater',
      email,
    }),
    jsonHeaders()
  );
  check(response, {
    'create creater returns 201': (res) => res.status === 201,
  });
}

function createClassmate(email, index) {
  const response = http.post(
    `${BASE_URL}/classmates`,
    JSON.stringify({
      name: `Test Classmate ${index}`,
      email,
    }),
    jsonHeaders()
  );
  check(response, {
    'create classmate returns 201': (res) => res.status === 201,
  });
}

function login(email) {
  const response = http.post(
    `${BASE_URL}/auth/login`,
    JSON.stringify({ email }),
    jsonHeaders()
  );
  check(response, {
    'login returns 200': (res) => res.status === 200,
  });
  return response.json('accessToken');
}

function createClass(token, capacity, suffix) {
  const response = http.post(
    `${BASE_URL}/classes`,
    JSON.stringify({
      title: `Concurrency Test Class ${suffix}`,
      description: 'k6 concurrency test class',
      price: 10000,
      capacity,
      enrollmentStartDate: '2026-01-01',
      enrollmentEndDate: '2026-12-31',
    }),
    authJsonHeaders(token)
  );
  check(response, {
    'create class returns 201': (res) => res.status === 201,
  });
  return response.json('id');
}

function openClass(token, classId) {
  const response = http.patch(
    `${BASE_URL}/classes/${classId}/open`,
    null,
    {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }
  );
  check(response, {
    'open class returns 200': (res) => res.status === 200,
  });
}

function jsonHeaders() {
  return {
    headers: {
      'Content-Type': 'application/json',
    },
  };
}

function authJsonHeaders(token) {
  return {
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
  };
}
