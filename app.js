const $=id=>document.getElementById(id);
const BASE='/FoodShare';
let role='',activeName='';


function goHome() {
role='';
activeName='';
$('portalArea').classList.add('hidden');
document.querySelectorAll('section').forEach(s=>s.classList.remove('active'));
$('portalHome').classList.add('active');
}

function showLogin(r) {
role=r;
document.querySelectorAll('section').forEach(s=>s.classList.remove('active'));
$('login').classList.add('active');
$('loginTitle').textContent=r+' Portal Login';
$('loginLabel').textContent=r+' Name';
$('portalName').value='';
$('portalName').placeholder='Enter your '+r.toLowerCase()+' name';
}

function enterPortal() {
let n=$('portalName').value.trim();
if(!n) {
alert('Please enter your name');
return;
}activeName=n;
document.querySelectorAll('section').forEach(s=>s.classList.remove('active'));
$('login').classList.remove('active');
$('portalHome').classList.remove('active');
$('portalArea').classList.remove('hidden');
$('donorNav').classList.toggle('hidden',role!=='Donor');
$('receiverNav').classList.toggle('hidden',role!=='Receiver');
$('portalWelcome').textContent=role+' Portal — '+activeName;
if(role==='Donor') {
$('donor').value=activeName;
showPage('donorDashboard');
} else showPage('find');
}

function showPage(id) {
document.querySelectorAll('#portalArea section').forEach(s=>s.classList.remove('active'));
$(id).classList.add('active');
if(id==='find')loadFoods();
if(id==='donorDashboard')loadDonorRequests();
if(id==='donorTracking'||id==='receiverTracking')loadTracking(role);
if(id==='donorHistory')loadHistory('Donor');
if(id==='receiverHistory')loadHistory('Receiver');
if(id==='communication') {
loadConversationChoices();
loadMessages();
}}
async function post(url,data) {
let r=await fetch(BASE+url,{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:new URLSearchParams(data)} );

let j=await r.json();
if(!r.ok)throw Error(j.error||'Request failed');
return j;
}

function node(tag,txt) {
let n=document.createElement(tag);
n.textContent=txt;
return n;
}
function card(title,detail) {
let c=document.createElement('div');
c.className='card';
c.append(node('h3',title),node('p',detail));
return c;
}
$('donateForm').onsubmit=async e=> {
e.preventDefault();
try{let x=await post('/api/donate',{donor:activeName,donorPhone:$('donorPhone').value,food:$('food').value,quantity:$('quantity').value,category:$('category').value,location:$('location').value,deadline:$('deadline').value,ingredients:$('ingredients').value} );

$('donateMessage').textContent=x.message;
e.target.reset();
$('donor').value=activeName;
} catch(x) {
$('donateMessage').textContent=x.message;
}};

async function loadFoods() {
let box=$('foodList');
box.replaceChildren(node('p','Loading...'));
try{let foods=await(await fetch(BASE+'/api/foods')).json();
box.replaceChildren();
if(!foods.length) {
box.append(node('p','No available food donations.'));
return;
}foods.forEach(f=> {
let c=card(f.foodName,'Donor: '+f.donor+' | Contact: '+f.donorPhone+' | Available: '+f.availableQuantity+' | Category: '+f.category+' | Pickup: '+f.location+' | Until: '+f.deadline+' | Ingredients: '+f.ingredients);
let b=node('button','Request this food');
b.className='btn';
b.onclick=()=>requestFood(f);
c.append(b);
box.append(c);
} );

} catch(e) {
box.textContent='Could not load food. Check that the Java server is running.';
}}
async function requestFood(f) {
let receiver=activeName,receiverPhone=prompt('Enter your contact number:');
if(!receiverPhone)return;
let receiverLocation=prompt('Enter your location:');
if(!receiverLocation)return;
let quantity=prompt('Required quantity (same unit as donor):');
if(!quantity)return;
try{let x=await post('/api/request',{foodId:f.id,receiver,receiverPhone,receiverLocation,quantity} );

alert(x.message);
loadFoods();
} catch(e) {
alert(e.message);
}}
async function allRequests() {
return await(await fetch(BASE+'/api/requests')).json();
}
async function loadDonorRequests() {
let box=$('donorRequestList');
box.replaceChildren();
try{let rs=await allRequests();
let mine=rs.filter(r=>r.donor.toLowerCase()===activeName.toLowerCase());
if(!mine.length) {
box.append(node('p','No requests have been received for your donations yet.'));
return;
}mine.slice().reverse().forEach(r=> {
let c=card(r.foodName+' — Receiver: '+r.receiver,'Receiver contact: '+r.receiverPhone+' | Receiver location: '+r.receiverLocation+' | Requested quantity: '+r.quantity+' | Available after acceptance: '+r.availableQuantity+' | Status: '+r.status);
if(r.status==='Pending') {
['Accepted','Rejected'].forEach(st=> {
let b=node('button',st);
b.className='btn';
b.onclick=()=>decision(r.id,st);
c.append(b);
} );

}box.append(c);
} );

} catch(e) {
box.append(node('p','Dashboard could not load: '+e.message));
}}
async function loadTracking(which) {
let box=$(which==='Donor'?'donorTrackingList':'receiverTrackingList');
box.replaceChildren();
try{let rs=await allRequests();
let mine=rs.filter(r=>(which==='Donor'?r.donor:r.receiver).toLowerCase()===activeName.toLowerCase());
if(!mine.length) {
box.append(node('p','No tracking records found.'));
return;
}mine.slice().reverse().forEach(r=> {
let c=card(r.foodName+' — '+r.donor+' → '+r.receiver,'Donor contact: '+r.donorPhone+' | Receiver contact: '+r.receiverPhone+' | Pickup location: '+r.donorLocation+' | Receiver location: '+r.receiverLocation+' | Quantity: '+r.quantity+' | Request status: '+r.status+' | Delivery status: '+r.tracking+' | Created: '+r.createdAt);
if(which==='Donor'&&r.status==='Accepted'&&r.tracking==='Accepted') {
let b=node('button','Mark Picked Up');
b.className='btn';
b.onclick=()=>tracking(r.id,'Picked Up');
c.append(b);
} if(which==='Donor'&&r.status==='Accepted'&&r.tracking==='Picked Up') {
let b=node('button','Mark Delivered');
b.className='btn';
b.onclick=()=>tracking(r.id,'Delivered');
c.append(b);
} if(which==='Receiver'&&(r.status==='Pending'||(r.status==='Accepted'&&r.tracking==='Accepted'))) {
let b=node('button','Cancel Request');
b.className='btn';
b.onclick=()=>cancelRequest(r.id);
c.append(b);
}box.append(c);
} );

} catch(e) {
box.append(node('p','Tracking could not load: '+e.message));
}}
async function decision(id,status) {
try{await post('/api/decision',{id,status} );

loadDonorRequests();
} catch(e) {
alert(e.message);
}}
async function tracking(id,status) {
try{await post('/api/tracking',{id,tracking:status} );

loadTracking('Donor');
} catch(e) {
alert(e.message);
}}
async function cancelRequest(id) {
if(!confirm('Cancel this food request?'))return;
try{await post('/api/cancel',{id,receiver:activeName} );

alert('Request cancelled.');
loadTracking('Receiver');
} catch(e) {
alert(e.message);
}}
async function loadHistory(who) {
let box=$(who==='Donor'?'donorHistoryList':'receiverHistoryList');
box.replaceChildren();
try{let hs=await(await fetch(BASE+'/api/history/'+who.toLowerCase())).json();
hs=hs.filter(h=>(who==='Donor'?h.donor:h.receiver).toLowerCase()===activeName.toLowerCase());
if(!hs.length) {
box.append(node('p','No history available yet.'));
return;
}hs.slice().reverse().forEach(h=>box.append(card(h.activity,h.time+' | Donor: '+h.donor+' | Receiver: '+h.receiver)));
} catch(e) {
box.append(node('p','History could not load.'));
}}
async function loadConversationChoices() {
try{let rs=(await allRequests()).filter(r=>role==='Donor'?r.donor.toLowerCase()===activeName.toLowerCase():r.receiver.toLowerCase()===activeName.toLowerCase());
let s=$('messageRequestId');
s.replaceChildren();
rs.forEach(r=> {
let o=node('option',r.foodName+' — '+r.donor+' / '+r.receiver);
o.value=r.id;
s.append(o);
} );

} catch(e) {
}}
$('messageForm').onsubmit=async e=> {
e.preventDefault();
let r=await allRequests();
let selected=r.find(x=>String(x.id)===$('messageRequestId').value);
if(!selected)return;
try{await post('/api/message',{requestId:selected.id,sender:activeName,text:$('messageText').value} );

$('messageText').value='';
$('messageStatus').textContent='Message sent.';
loadMessages();
} catch(x) {
$('messageStatus').textContent=x.message;
}};

async function loadMessages() {
let box=$('messageList');
box.replaceChildren();
try{let ms=await(await fetch(BASE+'/api/messages')).json();
ms=ms.filter(m=>(role==='Donor'?m.donor:m.receiver).toLowerCase()===activeName.toLowerCase());
if(!ms.length) {
box.append(node('p','No messages yet.'));
return;
}ms.slice().reverse().forEach(m=> {
let c=card(m.food+' — '+m.donor+' / '+m.receiver,'From: '+m.sender+' | '+m.time+' | '+m.text);
box.append(c);
} );

} catch(e) {
box.append(node('p','Messages could not load.'));
}}
