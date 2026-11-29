'use strict';
const $ = id => document.getElementById(id);
const pretty = x => JSON.stringify(x, null, 2);
const num = id => Number($(id).value);
const val = id => $(id).value;
let state = {}, currentQuiz = null, pending = 0;
const reduceMotion = matchMedia('(prefers-reduced-motion: reduce)').matches;
function loading(delta) {
  pending += delta;
  $('loadingBar').hidden = pending === 0;
  document.body.classList.toggle('is-busy', pending > 0);
}
function enter(node) { node.classList.remove('enter'); void node.offsetWidth; node.classList.add('enter'); }
function skeleton(node, count) { node.replaceChildren(...Array.from({length:count},()=>element('div',undefined,'skeleton'))); }


function notice(message, error = false) {
  $('notice').textContent = message;
  $('notice').className = error ? 'error' : '';
}

async function api(path, method = 'GET', data) {
  loading(1);
  try {
  const response = await fetch('/api' + path, {
    method,
    headers: data === undefined ? {} : { 'Content-Type': 'application/json' },
    body: data === undefined ? undefined : JSON.stringify(data)
  });
  if (response.status === 204) return null;
  const body = await response.json();
  if (!response.ok) throw new Error(body.message + (Object.keys(body.fields || {}).length ? ' — ' + pretty(body.fields) : ''));
  return body;
  } finally { loading(-1); }
}

function action(id, fn) {
  $(id).addEventListener('click', async e => {
    e.preventDefault();
    const button = $(id);
    if (button.dataset.pending) return;
    button.dataset.pending = '1'; button.setAttribute('aria-busy','true');
    try { await fn(); }
    catch (err) { notice(err.message, true); }
    finally { delete button.dataset.pending; button.removeAttribute('aria-busy'); }
  });
}

function element(tag, text, cls) {
  const node = document.createElement(tag);
  if (text !== undefined) node.textContent = text;
  if (cls) node.className = cls;
  return node;
}

function select(id, items, label) {
  const el = $(id), previous = el.value;
  el.replaceChildren();
  if (!items.length) el.append(new Option('Нет записей', ''));
  items.forEach(x => el.append(new Option(label(x), x.id)));
  if ([...el.options].some(o => o.value === previous)) el.value = previous;
}

function metricIcon(name) {
  return ({ 'Курсы': '▤', 'Пользователи': '◎', 'Задания': '✓', 'Тесты': '▥' })[name] || '•';
}

async function refresh() {
  const keys = ['courses', 'users', 'assignments', 'quizzes', 'enrollments', 'categories', 'tags', 'modules', 'lessons', 'submissions', 'questions', 'answer-options'];
  const values = await Promise.all(keys.map(k => api('/' + k)));
  state = Object.fromEntries(keys.map((k, i) => [k, values[i]]));

  $('metrics').replaceChildren();
  for (const [key, name] of [['courses', 'Курсы'], ['users', 'Пользователи'], ['assignments', 'Задания'], ['quizzes', 'Тесты']]) {
    const card = element('div', undefined, 'metric');
    card.append(element('strong', state[key].length), element('span', name));
    $('metrics').append(card);
  }

  select('student', state.users.filter(x => x.role === 'STUDENT'), x => `${x.name} (#${x.id})`);
  select('teacher', state.users.filter(x => x.role === 'TEACHER'), x => `${x.name} (#${x.id})`);
  select('enrollCourse', state.courses, x => x.title);
  select('assignment', state.assignments, x => x.title);
  select('quiz', state.quizzes, x => x.title);
  renderCourses();
  select('gradeId', state.submissions, x => `${state.users.find(u=>u.id===x.studentId)?.name || 'Студент'} — ${state.assignments.find(a=>a.id===x.assignmentId)?.title || 'Задание'} (#${x.id})`);
}

function renderCourses() {
  $('courseList').replaceChildren();
  const q = val('courseSearch').trim().toLowerCase();
  const filtered = state.courses.filter(c => [c.title,c.description,...state.tags.filter(t=>(c.tagIds||[]).includes(t.id)).map(t=>t.name)].join(' ').toLowerCase().includes(q));
  if(!filtered.length) $('courseList').append(element('p','Курсы не найдены. Попробуйте другой запрос.','empty-state'));
  filtered.forEach((c, index) => {
    const teacher = state.users.find(u => u.id === c.teacherId);
    const category = state.categories.find(x => x.id === c.categoryId);
    const modules = state.modules.filter(m => m.courseId === c.id);
    const lessonCount = state.lessons.filter(l => modules.some(m => m.id === l.moduleId)).length;
    const tags = state.tags.filter(t => (c.tagIds || []).includes(t.id));

    const card = element('article', undefined, 'card enter'); card.style.setProperty('--i',Math.min(index,5));
    const cover = element('div', undefined, 'course-cover');
    cover.append(element('span', `TRACK / ${String(index+1).padStart(2,'0')}`, 'cover-badge'), element('span', /spring/i.test(c.title)?'JPA':/hibernate|orm/i.test(c.title)?'ORM':'Java', 'cover-symbol'));

    const body = element('div', undefined, 'course-body');
    body.append(
      element('small', `${category?.name || 'Программирование'} · Курс №${c.id}`),
      element('h3', c.title),
      element('p', c.description || 'Описание курса пока не заполнено.')
    );

    const chips = element('div', undefined, 'chips');
    chips.append(element('span', `Модули: ${modules.length}`, 'chip'));
    chips.append(element('span', `Уроки: ${lessonCount}`, 'chip'));
    if (tags.length) {
      tags.forEach(tag => chips.append(element('span', tag.name, 'chip')));
    }
    body.append(chips, element('p', `Преподаватель: ${teacher?.name || c.teacherId}`, 'teacher-line'));

    const openButton = element('button', 'Программа курса →');
    openButton.onclick = async () => {
      try {
        skeleton($('structure'),1);
        const detail = await api(`/courses/${c.id}/structure`);
        const section = element('article', undefined, 'soft-panel');
        section.append(element('span', 'ПРОГРАММА КУРСА', 'section-number'), element('h3', detail.course.title));
        if (detail.course.description) section.append(element('p', detail.course.description));
        if (!detail.modules.length) section.append(element('p', 'Модули пока не добавлены', 'muted'));
        for (const m of detail.modules) {
          const block = element('details', undefined, 'module-block'); block.open = m === detail.modules[0];
          block.append(element('summary', `${String(m.module.orderIndex+1).padStart(2,'0')} / ${m.module.title}`));
          if (m.module.description) block.append(element('p', m.module.description));
          for (const l of m.lessons) {
            const lesson = element('div', undefined, 'lesson-block');
            lesson.append(element('h4', l.lesson.title), element('p', l.lesson.content));
            for (const material of l.materials) lesson.append(element('p', `Материал: ${material.title} — ${material.url}`));
            for (const a of l.assignments) lesson.append(element('p', `Задание: ${a.title}`));
            for (const sc of l.schedules) lesson.append(element('p', `Занятие: ${new Date(sc.startsAt).toLocaleString()} · ${sc.location}`));
            block.append(lesson);
          }
          section.append(block);
        }
        const close = element('button','Закрыть программу','secondary');close.onclick=()=>{$('structure').replaceChildren();openButton.focus();};section.append(close);$('structure').replaceChildren(section);enter(section);
        $('structure').focus();
        $('structure').scrollIntoView({ behavior: reduceMotion?'auto':'smooth', block: 'start' });
      } catch (e) {
        $('structure').replaceChildren();notice(e.message, true);
      }
    };

    body.append(openButton);
    card.append(cover, body);
    $('courseList').append(card);
  });
}

function resultRow(label, value) {
  const row = element('div', undefined, 'result-row');
  row.append(element('span', label), element('strong', value ?? '—'));
  return row;
}

function showStats(courses, stats) {
  const node = $('studentStats');
  node.replaceChildren();
  node.append(
    resultRow('Курсы', stats.courses),
    resultRow('Отправленные работы', stats.submittedAssignments),
    resultRow('Проверенные работы', stats.gradedAssignments),
    resultRow('Средний балл за работы', stats.averageAssignmentPercent == null ? '—' : `${Number(stats.averageAssignmentPercent).toFixed(1)}%`),
    resultRow('Попытки тестов', stats.quizAttempts),
    resultRow('Средний результат тестов', stats.averageQuizPercent == null ? '—' : `${Number(stats.averageQuizPercent).toFixed(1)}%`)
  );
  for (const course of courses) node.append(element('p', course.title, 'chip'));
  const summary=$('learningSummary'); summary.replaceChildren();
  const fmt=n=>n==null?'—':`${Number(n).toFixed(0)}%`;
  const entries=[['Учебный план',stats.courses,stats.courses?'Курсы, на которые вы записаны':'Выберите первый курс',null],['Практические работы',`${stats.gradedAssignments} / ${stats.submittedAssignments}`,'Проверено из отправленных',stats.submittedAssignments?100*stats.gradedAssignments/stats.submittedAssignments:null],['Результат тестов',fmt(stats.averageQuizPercent),stats.quizAttempts?`Попыток: ${stats.quizAttempts}`:'Пройдите первый тест',stats.averageQuizPercent]];
  for(const [label,value,desc,progress] of entries){const tile=element('div',undefined,'summary-tile');tile.append(element('small',label),element('strong',value),element('p',desc));if(progress!=null){const bar=element('progress');bar.max=100;bar.value=progress;bar.setAttribute('aria-label',label);tile.append(bar);}summary.append(tile);}enter(summary);
}

function showWorks(items) {
  const node = $('workList');
  node.replaceChildren();
  if (!items.length) node.append(element('p', 'Пока нет отправленных работ', 'muted'));
  for (const item of items) {
    const card = element('div', undefined, 'work-result');
    const assignment = state.assignments.find(x => x.id === item.assignmentId);
    card.append(
      element('strong', assignment?.title || `Задание №${item.assignmentId}`),
      resultRow('ID решения', item.id),
      resultRow('Оценка', item.score == null ? 'На проверке' : `${item.score}${assignment ? ` / ${assignment.maxScore}` : ''}`),
      element('p', item.content || '')
    );
    if (item.feedback) card.append(element('p', `Комментарий: ${item.feedback}`));
    node.append(card);
  }
}

for (const b of document.querySelectorAll('nav button')) {
  b.addEventListener('click', () => {
    document.querySelectorAll('nav button').forEach(n => {
      n.classList.toggle('active', n === b);
      if (n === b) n.setAttribute('aria-current', 'page');
      else n.removeAttribute('aria-current');
    });
    document.querySelectorAll('.tab').forEach(t => { t.hidden = t.id !== b.dataset.tab; if(!t.hidden)enter(t); });
    $('crumb').textContent=b.querySelector('span:last-child').textContent;notice('');
    if(b.dataset.tab==='admin') listRecords().catch(e=>notice(e.message,true));
    if(b.dataset.tab==='learning') loadStudent().catch(e=>notice(e.message,true));
    window.scrollTo(0,0);
  });
}

action('refresh', async () => { await refresh(); if(!$('learning').hidden)await loadStudent(); if(!$('admin').hidden)await listRecords(); notice('Данные обновлены'); });
$('courseSearch').oninput=()=>{if(state.courses)renderCourses();};
action('startLearning',async()=>document.querySelector('[data-tab=learning]').click());
action('heroCatalog', async () => { $('catalogHeading').scrollIntoView({behavior:reduceMotion?'auto':'smooth'}); });
action('enroll', async () => {
  await api(`/courses/${num('enrollCourse')}/enroll`, 'POST', { studentId: num('student') });
  await refresh();
  await loadStudent();notice('Вы записаны на курс');
});
action('unenroll', async () => {
  await api(`/courses/${num('enrollCourse')}/enroll/${num('student')}`, 'DELETE');
  await refresh();
  await loadStudent();notice('Запись удалена');
});
async function loadStudent(){if(!num('student')){ $('studentStats').replaceChildren();$('workList').replaceChildren();$('learningSummary').replaceChildren();$('nextStep').hidden=true;return;} const id=num('student');const [courses,stats,works]=await Promise.all([api(`/users/${id}/courses`),api(`/users/${id}/stats`),api(`/users/${id}/assignments`)]);if(num('student')===id){showStats(courses,stats);showWorks(works);showNextStep(courses,stats,works);}}
$('student').addEventListener('change',()=>{$('nextStep').hidden=true;$('learningSummary').replaceChildren();$('studentStats').replaceChildren();$('workList').replaceChildren();$('quizForm').replaceChildren();$('quizResult').textContent='';loadStudent().catch(e=>notice(e.message,true));});
function showNextStep(courses,stats,works){
  const panel=$('nextStep');panel.replaceChildren();const copy=element('div');copy.append(element('small','ВАШ СЛЕДУЮЩИЙ ШАГ','index-label'));
  const courseIds=new Set(courses.map(c=>c.id));const active=new Set(state.enrollments.filter(e=>e.studentId===num('student')&&e.status==='ACTIVE').map(e=>e.courseId));
  const moduleIds=new Set(state.modules.filter(m=>active.has(m.courseId)).map(m=>m.id));const lessonIds=new Set(state.lessons.filter(l=>moduleIds.has(l.moduleId)).map(l=>l.id));
  const assignment=state.assignments.find(a=>lessonIds.has(a.lessonId)&&!works.some(w=>w.assignmentId===a.id)&&(!a.dueDate||new Date(a.dueDate)>new Date()));const quiz=state.quizzes.find(q=>moduleIds.has(q.moduleId));let text,button,fn;
  if(!courseIds.size){text='Начните с выбора курса';button='Открыть каталог';fn=()=>document.querySelector('[data-tab=courses]').click();}
  else if(assignment){text=assignment.title;button='К заданию';fn=()=>{$('assignment').value=assignment.id;$('solution').scrollIntoView({block:'center',behavior:reduceMotion?'auto':'smooth'});$('solution').focus({preventScroll:true});};}
  else if(quiz&&!stats.quizAttempts){text='Проверьте свои знания: '+quiz.title;button='Открыть тест';fn=()=>{$('quiz').value=quiz.id;$('loadQuiz').click();$('quiz').scrollIntoView({block:'center',behavior:reduceMotion?'auto':'smooth'});};}
  else {text='Закрепите знания: вернитесь к программе курса';button='К курсам';fn=()=>document.querySelector('[data-tab=courses]').click();}
  copy.append(element('strong',text));const b=element('button',button+' →','accent-button');b.onclick=fn;panel.append(copy,b);panel.hidden=false;
}
action('stats', async () => { showStats(await api(`/users/${num('student')}/courses`), await api(`/users/${num('student')}/stats`)); });
action('work', async () => { showWorks(await api(`/users/${num('student')}/assignments`)); });
action('submitWork', async () => {
  const result = await api(`/assignments/${num('assignment')}/submit`, 'POST', { studentId: num('student'), content: val('solution') });
  await refresh();await loadStudent();$('solution').value='';
  notice('Решение сохранено');
});

action('loadQuiz', async () => {
  currentQuiz = await api(`/quizzes/${num('quiz')}/questions`);
  const form = $('quizForm');
  form.replaceChildren();
  $('quizResult').textContent = '';
  for (const q of currentQuiz.questions) {
    const field = element('fieldset', undefined, 'question');
    field.append(element('legend', q.text));
    for (const o of q.options) {
      const label = element('label');
      const input = element('input');
      input.type = q.type === 'SINGLE_CHOICE' ? 'radio' : 'checkbox';
      input.name = String(q.id);
      input.value = o.id;
      label.append(input, document.createTextNode(o.text));
      field.append(label);
    }
    form.append(field);
  }
  const progressBox=element('div',undefined,'question-progress');const count=element('span');const progress=element('progress');progress.max=currentQuiz.questions.length||1;progress.setAttribute('aria-label','Отвечено вопросов');progressBox.append(count,progress);form.prepend(progressBox);
  const update=()=>{const n=currentQuiz.questions.filter(q=>form.querySelector(`input[name="${q.id}"]:checked`)).length;count.textContent=`Отвечено: ${n} из ${currentQuiz.questions.length}`;progress.value=n;};form.onchange=update;update();
  const submit = element('button', 'Завершить тест');
  submit.type = 'submit';
  form.append(submit);
});

$('quizForm').onsubmit = async e => {
  e.preventDefault();
  const submit=e.target.querySelector('button[type=submit]');if(submit?.disabled)return;if(submit)submit.disabled=true;
  try {
    const answers = {};
    for (const q of currentQuiz.questions) {
      answers[q.id] = [...e.target.querySelectorAll(`input[name="${q.id}"]:checked`)].map(x => Number(x.value));
    }
    const result = await api(`/quizzes/${currentQuiz.quiz.id}/take`, 'POST', { studentId: num('student'), answers });
    $('quizResult').textContent = `Результат: ${result.score}/${result.totalQuestions} (${result.percent}%). ${result.passed ? 'Тест пройден' : 'Тест не пройден'}`;
    $('quizResult').className=result.passed?'quiz-success':'quiz-fail';
    await loadStudent();notice('Результат сохранён');
  } catch (err) {
    notice(err.message, true);
  } finally {if(submit)submit.disabled=false;}
};

const sample = () => {
  const first = k => state[k]?.[0]?.id || 1;
  const teacher = state.users?.find(x => x.role === 'TEACHER')?.id || 1;
  const student = state.users?.find(x => x.role === 'STUDENT')?.id || 2;
  const future = new Date(Date.now() + 86400000).toISOString();
  return {
    'users': { name: 'Новый студент', email: 'new@example.test', role: 'STUDENT' },
    'profiles': { userId: student, bio: 'О себе', avatarUrl: null },
    'categories': { name: 'Новая категория' },
    'tags': { name: 'Новый тег' },
    'courses': { title: 'Новый курс', description: 'Описание курса', categoryId: first('categories'), teacherId: teacher, tagIds: [] },
    'modules': { courseId: first('courses'), title: 'Новый модуль', orderIndex: 10, description: 'Описание' },
    'lessons': { moduleId: first('modules'), title: 'Новый урок', content: 'Материал урока', orderIndex: 10 },
    'lesson-materials': { lessonId: first('lessons'), title: 'Материал', url: 'https://hibernate.org/' },
    'lesson-schedules': { lessonId: first('lessons'), startsAt: future, endsAt: new Date(Date.now() + 90000000).toISOString(), location: 'Онлайн' },
    'assignments': { lessonId: first('lessons'), title: 'Новое задание', description: 'Условие', dueDate: future, maxScore: 100, teacherId: teacher },
    'enrollments': { status: 'COMPLETED' },
    'submissions': null,
    'quizzes': { moduleId: first('modules'), title: 'Новый тест', passingPercent: 60 },
    'questions': { quizId: first('quizzes'), text: 'Новый вопрос', type: 'SINGLE_CHOICE' },
    'answer-options': { questionId: first('questions'), text: 'Ответ', correct: false },
    'quiz-submissions': null,
    'course-reviews': { courseId: first('courses'), studentId: student, rating: 5, comment: 'Отзыв' }
  };
};

const labels = {
  'users': 'Пользователи', 'profiles': 'Профили', 'categories': 'Категории', 'tags': 'Теги', 'courses': 'Курсы',
  'modules': 'Модули', 'lessons': 'Уроки', 'lesson-materials': 'Материалы', 'lesson-schedules': 'Расписание',
  'assignments': 'Задания', 'enrollments': 'Записи на курс', 'submissions': 'Решения', 'quizzes': 'Тесты',
  'questions': 'Вопросы', 'answer-options': 'Варианты ответа', 'quiz-submissions': 'Результаты тестов', 'course-reviews': 'Отзывы'
};
Object.entries(labels).forEach(([k, v]) => $('resource').append(new Option(v, k)));

const fieldNames={name:'Название / имя',email:'Email',role:'Роль',userId:'Пользователь',bio:'О себе',avatarUrl:'Ссылка на аватар',title:'Название',description:'Описание',categoryId:'Категория',teacherId:'Преподаватель',tagIds:'Теги',courseId:'Курс',orderIndex:'Порядок',moduleId:'Модуль',content:'Содержание',lessonId:'Урок',url:'Ссылка',startsAt:'Начало',endsAt:'Окончание',location:'Место',dueDate:'Срок сдачи',maxScore:'Максимальный балл',status:'Статус',passingPercent:'Проходной процент',quizId:'Тест',text:'Текст',type:'Тип вопроса',questionId:'Вопрос',correct:'Правильный ответ',studentId:'Студент',rating:'Рейтинг',comment:'Комментарий'};
const refs={userId:'users',teacherId:'users',studentId:'users',categoryId:'categories',courseId:'courses',moduleId:'modules',lessonId:'lessons',quizId:'quizzes',questionId:'questions',tagIds:'tags'};
const enums={role:['STUDENT','TEACHER','ADMIN'],status:['ACTIVE','COMPLETED'],type:['SINGLE_CHOICE','MULTIPLE_CHOICE']};
let adminRows=[], editing=null, editorFields={};
function displayName(item){return item.title||item.name||item.text||item.comment||item.email||`Запись №${item.id}`;}
function formData(){const result={};for(const [key,f] of Object.entries(editorFields)){const {node,kind}=f;let v=node.value;if(kind==='boolean')v=node.checked;else if(kind==='multiple')v=[...node.selectedOptions].map(o=>Number(o.value));else if(kind==='number')v=v===''?null:Number(v);else if(kind==='date')v=v?new Date(v).toISOString():null;else if(key==='avatarUrl'&&!v)v=null;result[key]=v;}return result;}
function syncJson(){ $('payload').value=Object.keys(editorFields).length?pretty(formData()):''; }
function renderEditor(data){const root=$('recordFields');root.replaceChildren();editorFields={};if(!data){root.append(element('p','Эта запись создаётся через учебный сценарий. Здесь доступен просмотр и удаление.','muted'));syncJson();return;}
 for(const [key,value] of Object.entries(data)){const label=element('label',fieldNames[key]||key);let node,kind='text';
 if(refs[key]){node=element('select');kind=key==='tagIds'?'multiple':'number';node.multiple=kind==='multiple';if(node.multiple)node.size=3;else node.append(new Option('Выберите…',''));let options=state[refs[key]]||[];if(key==='teacherId')options=options.filter(x=>x.role==='TEACHER');if(key==='studentId')options=options.filter(x=>x.role==='STUDENT');for(const x of options){const o=new Option(`${displayName(x)} (#${x.id})`,x.id);o.selected=node.multiple?(value||[]).includes(x.id):x.id===value;node.append(o);}if(!node.multiple)node.value=value??'';}
 else if(enums[key]){node=element('select');enums[key].forEach(v=>node.append(new Option(v,v)));node.value=value;}
 else if(typeof value==='boolean'){node=element('input');node.type='checkbox';node.checked=value;kind='boolean';label.classList.add('check-field');}
 else if(['dueDate','startsAt','endsAt'].includes(key)){node=element('input');node.type='datetime-local';node.step='1';kind='date';if(value){const d=new Date(value);if(!isNaN(d))node.value=new Date(d.getTime()-d.getTimezoneOffset()*60000).toISOString().slice(0,19);}}
 else if(typeof value==='number'){node=element('input');node.type='number';node.value=value;kind='number';}
 else {node=element(['description','content','bio','comment','text'].includes(key)?'textarea':'input');if(node.tagName==='TEXTAREA')node.rows=3;else if(key==='email')node.type='email';node.value=value??'';}
 node.addEventListener('input',syncJson);node.addEventListener('change',syncJson);label.append(node);root.append(label);editorFields[key]={node,kind};}
 syncJson();}
function resetEditor(){const key=val('resource'),template=sample()[key];renderResourceGroups();editing=null;$('recordId').value='';$('editorTitle').textContent='Новая запись';$('editorBadge').textContent='Создание';$('create').disabled=!template||key==='enrollments';$('update').disabled=true;$('remove').disabled=true;renderEditor(template);renderRows();}
function chooseRecord(item){const key=val('resource'),template=sample()[key];editing=item;$('recordId').value=item.id;$('editorTitle').textContent=displayName(item);$('editorBadge').textContent=`Запись #${item.id}`;$('create').disabled=true;$('update').disabled=!template;$('remove').disabled=false;let body=template?Object.fromEntries(Object.keys(template).map(k=>[k,item[k]===undefined?template[k]:item[k]])):null;if(key==='assignments'&&body){const lesson=state.lessons.find(l=>l.id===item.lessonId);const module=state.modules.find(m=>m.id===lesson?.moduleId);body.teacherId=state.courses.find(c=>c.id===module?.courseId)?.teacherId||body.teacherId;}renderEditor(body);$('adminResult').textContent=pretty(item);renderRows();}
function renderRows(){const root=$('rows');root.replaceChildren();const q=val('recordSearch').trim().toLowerCase();const rows=adminRows.filter(x=>pretty(x).toLowerCase().includes(q));$('rowCount').textContent=`${rows.length} записей`;if(!rows.length){root.append(element('p','Записей не найдено','muted empty'));return;}for(const item of rows){const b=element('button',undefined,'record'+(editing?.id===item.id?' selected':''));b.append(element('strong',displayName(item)),element('small',`#${item.id}${item.email?' · '+item.email:item.status?' · '+item.status:''}`));b.onclick=()=>chooseRecord(item);root.append(b);}}
async function listRecords(){const key=val('resource');if(!adminRows.length)skeleton($('rows'),2);let rows;try{rows=await api('/'+key);}catch(e){if(val('resource')===key)renderRows();throw e;}if(val('resource')!==key)return;adminRows=rows;renderRows();}
const resourceGroups=[['Люди',['users','profiles']],['Каталог',['courses','categories','tags','modules','lessons','lesson-materials','lesson-schedules']],['Обучение',['enrollments','assignments','submissions','course-reviews']],['Тесты',['quizzes','questions','answer-options','quiz-submissions']]];
function renderResourceGroups(){const root=$('resourceGroups');root.replaceChildren();for(const [name,keys] of resourceGroups){const b=element('button',name,'group-button'+(keys.includes(val('resource'))?' selected':''));b.type='button';b.onclick=()=>{$('resource').value=keys[0];$('resource').onchange();};root.append(b);}}
$('resource').onchange=()=>{adminRows=[];$('recordSearch').value='';resetEditor();listRecords().catch(e=>notice(e.message,true));};
$('recordSearch').oninput=renderRows;$('recordForm').onsubmit=e=>e.preventDefault();
action('newRecord',async()=>resetEditor());action('list',listRecords);
action('applyJson',async()=>{const template=sample()[val('resource')];if(!template)throw new Error('Нет редактируемых полей');const data=JSON.parse(val('payload'));renderEditor(Object.fromEntries(Object.keys(template).map(k=>[k,data[k]===undefined?template[k]:data[k]])));});
for(const [id,method] of [['create','POST'],['update','PUT'],['remove','DELETE']])action(id,async()=>{const key=val('resource');const recordId=num('recordId');if(method!=='POST'&&!recordId)throw new Error('Выберите запись');if(method==='DELETE'&&!confirm('Удалить запись и зависимые данные?'))return;const result=await api('/'+key+(method==='POST'?'':'/'+recordId),method,method==='DELETE'?undefined:formData());await refresh();await listRecords();if(result&&result.id)chooseRecord(result);else resetEditor();$('adminResult').textContent=pretty(result??{status:'Удалено'});notice('Операция выполнена');});
action('grade',async()=>{if(!num('gradeId'))throw new Error('Выберите работу');if(!val('score').trim())throw new Error('Укажите балл');const result=await api(`/submissions/${num('gradeId')}/grade`,'PUT',{teacherId:num('teacher'),score:num('score'),feedback:val('feedback')});$('adminResult').textContent=pretty(result);await refresh();await listRecords();notice('Оценка сохранена');});
const labModes=['java','sql','row']; let labMode='java';
const labExamples={java:{code:'Course course = new Course();\ncourse.setTitle("Hibernate");\nrepository.save(course);',caption:'Java · сокращённый фрагмент сохранения'},sql:{code:'INSERT INTO courses (title, …)\nVALUES (\'Hibernate\', …);',caption:'SQL · Hibernate формирует запрос (схематично)'},row:{caption:'PostgreSQL · условная строка таблицы courses'}};
function renderLab(mode){labMode=mode;const root=$('labOutput');root.replaceChildren();document.querySelectorAll('[data-lab]').forEach(b=>b.setAttribute('aria-pressed',String(b.dataset.lab===mode)));if(mode==='row'){const table=element('table');const head=element('tr');['id','title'].forEach(x=>head.append(element('th',x)));const row=element('tr');['1','Hibernate'].forEach(x=>row.append(element('td',x)));const thead=element('thead');thead.append(head);const tbody=element('tbody');tbody.append(row);table.append(thead,tbody);root.append(table);}else{root.append(element('pre',labExamples[mode].code));}$('labCaption').textContent=labExamples[mode].caption+' · пример';enter(root);}
document.querySelectorAll('[data-lab]').forEach(b=>b.onclick=()=>renderLab(b.dataset.lab));$('labNext').onclick=()=>renderLab(labModes[(labModes.indexOf(labMode)+1)%labModes.length]);renderLab('java');
skeleton($('metrics'),4);skeleton($('courseList'),2);
refresh().then(resetEditor).catch(e=>{ $('metrics').replaceChildren();$('courseList').replaceChildren(element('p','Не удалось загрузить каталог. Нажмите «Обновить».','empty-state'));notice(e.message,true); });
