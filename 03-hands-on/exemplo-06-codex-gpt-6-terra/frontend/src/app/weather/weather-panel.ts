import { ChangeDetectionStrategy, Component, inject, signal, OnDestroy } from '@angular/core';
import { ReactiveFormsModule, FormControl } from '@angular/forms';
import { Subscription } from 'rxjs';
import { WeatherApi } from './weather-api';
import { City, Weather } from './weather.models';
@Component({selector:'app-weather-panel', imports:[ReactiveFormsModule], templateUrl:'./weather-panel.html', changeDetection:ChangeDetectionStrategy.OnPush})
export class WeatherPanel implements OnDestroy {
 private api=inject(WeatherApi); private request?:Subscription; private sequence=0; private retryAction=()=>{};
 name=new FormControl('',{nonNullable:true}); invalid=signal(false); state=signal('idle'); locating=signal(false); locationError=signal(''); cities=signal<City[]>([]); weather=signal<Weather|null>(null); city=signal<City|null>(null); coords=signal<[number,number]|null>(null); query=signal(''); error=signal('');
 search(){const name=this.name.value.trim(); if(name.length<2||name.length>100){this.invalid.set(true);return;} this.invalid.set(false); this.locationError.set(''); this.query.set(name); this.retryAction=()=>this.search(); this.cancel(); const seq=this.sequence; this.state.set('searching'); this.request=this.api.cities(name).subscribe({next: cities=>{if(seq!==this.sequence)return;this.cities.set(cities); if(cities.length===1)this.select(cities[0]);else this.state.set(cities.length?'choosing':'empty');},error:e=>this.fail(e,seq)});}
 select(city:City){this.city.set(city);this.coords.set(null);this.load(city.latitude,city.longitude);}
 load(lat:number,lon:number){this.retryAction=()=>this.load(lat,lon);this.cancel();const seq=this.sequence;this.state.set('loading');this.request=this.api.weather(lat,lon).subscribe({next:w=>{if(seq===this.sequence){this.weather.set(w);this.state.set('success');}},error:e=>this.fail(e,seq)});}
 locate(){this.cancel();const seq=this.sequence;this.locating.set(true);this.locationError.set('');if(typeof navigator==='undefined'||!('geolocation' in navigator)){this.locating.set(false);this.locationError.set('Não foi possível obter sua localização.');return;} navigator.geolocation.getCurrentPosition(p=>{if(seq!==this.sequence)return;this.locating.set(false);this.city.set(null);this.coords.set([p.coords.latitude,p.coords.longitude]);this.load(p.coords.latitude,p.coords.longitude);},e=>{if(seq!==this.sequence)return;this.locating.set(false);this.locationError.set(e.code===1?'Permissão de localização negada. Busque pelo nome da cidade.':'Não foi possível obter sua localização.');},{enableHighAccuracy:false,timeout:10000,maximumAge:600000});}
 fail(e:{status:number;error?:{detail?:string}},seq:number){if(seq!==this.sequence)return;this.error.set(e.status===0?'Não foi possível conectar ao servidor.':e.status===504?'O serviço de clima demorou para responder. Tente novamente.':e.status===400?(e.error?.detail||'Não foi possível realizar a busca.'):'Serviço de clima indisponível. Tente novamente em instantes.');this.state.set('error');}
 retry(){this.retryAction();} cancel(){this.request?.unsubscribe();this.sequence++;this.locating.set(false);} ngOnDestroy(){this.cancel();}
 details(c:City){return [c.admin2&&c.admin2!==c.name?c.admin2:null,[c.admin1,c.country].filter(Boolean).join(', ')].filter(Boolean).join(' — ');}
 region(c:City){return [c.admin1,c.country].filter(Boolean).join(", ");}
 round(n:number){return Math.round(n);}
}
