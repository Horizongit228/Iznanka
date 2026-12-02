"""Original procedural horror sound design; no Minecraft or television samples."""
import math, random, struct, subprocess, sys, tempfile, wave, shutil
from pathlib import Path
RATE=22050
SPECS=[["ambient",2.4,48,29,0.36],["hurt",0.76,112,54,0.65],["death",3.1,74,24,0.6],["step",0.42,67,35,0.54],["curse",2.2,45,91,0.48],["phase",1.9,54,106,0.65],["apparition",1.7,62,38,0.48],["impact",0.72,89,32,0.72],["demogorgon_ambient",1.6,42,88,0.75],["demogorgon_hurt",0.65,78,45,0.85],["demogorgon_death",1.9,56,24,0.67],["demogorgon_attack",1,52,125,0.92],["demodog_ambient",1.6,108,143,0.75],["demodog_hurt",0.65,144,100,0.85],["demodog_death",1.9,122,79,0.67],["demodog_attack",1,118,180,0.92],["demobat_ambient",1.6,174,198,0.75],["demobat_hurt",0.65,210,155,0.85],["demobat_death",1.9,188,134,0.67],["demobat_attack",1,184,235,0.92]]
out=Path(sys.argv[1])/'assets'/'iznanka'/'sounds'/'vecna'
out.mkdir(parents=True,exist_ok=True)
if not shutil.which('ffmpeg'):
    raise SystemExit('Install FFmpeg (ffmpeg on PATH) to encode original Vecna sounds.')
for index,(name,duration,start,end,noise_level) in enumerate(SPECS):
    rng=random.Random(6001+index)
    phase=phase2=0.0
    low=0.0
    data=bytearray()
    for i in range(round(duration*RATE)):
        t=i/RATE
        p=t/duration
        freq=start+(end-start)*p+5*math.sin(2*math.pi*(2.1*t+0.12))
        phase+=2*math.pi*freq/RATE
        phase2+=2*math.pi*(freq*1.013+2)/RATE
        low=.94*low+.06*rng.uniform(-1,1)
        breath=low*1.8
        voice=(math.sin(phase)*.34+math.sin(phase*2)*.14+math.sin(phase*3.01)*.11+math.sin(phase2)*.18)
        formant=(.65+.35*math.sin(2*math.pi*(3.3*t)))
        grit=(math.sin(phase*5.2)*.07+math.sin(phase*8.9)*.035+breath*noise_level)*formant
        if name=='step':
            env=math.exp(-t*15)*min(1,t/.012)
            val=(math.sin(phase)*.48+breath*.85)*env
        elif name in ('hurt','impact'):
            env=min(1,t/.025)*math.exp(-p*3.4)
            val=(voice+grit+math.sin(phase*.5)*.24)*env
        elif name in ('curse','phase'):
            env=min(1,t/.13)*max(0,1-p)**.55
            val=(voice+grit+math.sin(phase*1.49)*.16+math.sin(2*math.pi*(160*t+24*t*t))*.09)*env
        else:
            env=min(1,t/.17)*max(0,1-p)**.8
            val=(voice*formant+grit+math.sin(phase*.5)*.15)*env
        val*=min(1,(duration-t)/.045)
        val=math.tanh(val*1.4)*.72
        data.extend(struct.pack('<h',int(max(-1,min(1,val))*32767)))
    with tempfile.TemporaryDirectory() as temp:
        wav=Path(temp)/'source.wav'
        with wave.open(str(wav),'wb') as handle:
            handle.setnchannels(1);handle.setsampwidth(2);handle.setframerate(RATE);handle.writeframes(data)
        subprocess.run(['ffmpeg','-hide_banner','-loglevel','error','-y','-i',str(wav),'-c:a','libvorbis','-q:a','4',str(out/(name+'.ogg'))],check=True)
    print('Generated original sound:',name)
