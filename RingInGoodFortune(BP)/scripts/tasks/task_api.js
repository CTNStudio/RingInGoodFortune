function showTasksIndex(player){
  let tasksIndexPage=new ActionFormData();
  tasksIndexPage.title("%ring_in_good_fortune.text.tasksIndexTitle");
  tasksIndexPage.body("%ring_in_good_fortune.text.tasksIndex");
  tasksIndexPage.button("%ring_in_good_fortune.text.return_to_menu");
  tasksIndexPage.button("%ring_in_good_fortune.text.importTask");
  const length=TaskData.length;
  for(let i=0;i<length;i++){
    let chapterName=TaskData[i].chapter_name;
    tasksIndexPage.button(`%${chapterName}`);
  };
  tasksIndexPage.show(player).then((response)=>{
    if (response.canceled) return;
    if (response.selection==0) showMenuIndex(player)
    else if(response.selection==1) showImportTask(player)
    else{
      let chapter=TaskData[response.selection-2];
      showChapterTaskList(chapter,player);
    }
  });
}

function showChapterTaskList(chapter,player){
  let chapterTaskList=chapter.tasks;
  let chapterTaskListPage=new ActionFormData();
  chapterTaskListPage.title(`%${chapter.chapter_name}`);
  chapterTaskListPage.body(`%${chapter.chapter_introduction}`);
  const length=chapterTaskList.length;
  chapterTaskListPage.button(`%ring_in_good_fortune.text.return_to_all_chapters`)
  for(let i=0;i<length;i++){
    let taskName=chapterTaskList[i].task_name;
    const taskId=chapterTaskList[i].task_id;
    if((!chapterTaskList[i].need_unlock)||(chapterTaskList[i].need_unlock&&player.hasTag(`ring_in_good_fortune:unlocked_task.${taskId}`))){
      const isTaskFinished=player.hasTag(`ring_in_good_fortune:completed_task.${taskId}`);
      const isAwardClaimed=player.hasTag(`ring_in_good_fortune:claimed_award.${taskId}`);
      if (isTaskFinished&&isAwardClaimed) chapterTaskListPage.button({rawtext:[{translate:"ring_in_good_fortune.text.task_finished_name",with:{rawtext:[{translate:`%${taskName}`}]}}]},`textures/ui/tasks/task_${taskId}`)
      else if (isTaskFinished&&!isAwardClaimed) chapterTaskListPage.button({rawtext:[{translate:"ring_in_good_fortune.text.claim_award_name",with:{rawtext:[{translate:`%${taskName}`}]}}]},`textures/ui/tasks/task_${taskId}`)
      else chapterTaskListPage.button(`%${taskName}`,`textures/ui/tasks/task_${taskId}`)
    }
  };
  chapterTaskListPage.show(player).then((response)=>{
    if(response.canceled) return;
    if(response.selection==0){
      showTasksIndex(player)
    }
    else{
      let task=chapterTaskList[response.selection-1]
      showTask(chapter,task,player);
    }
  });
}

function showTask(chapter,task,player){
  let taskPage = new MessageFormData();
  const requirements=task.requirement;
  const award=task.award;
  const taskId=task.task_id;
  const isTaskFinished=player.hasTag(`ring_in_good_fortune:completed_task.${taskId}`);
  const isAwardClaimed=player.hasTag(`ring_in_good_fortune:claimed_award.${taskId}`);
  taskPage.title(`%${task.task_name}`)
  let taskBody={
    rawtext:[
      {translate: `${task.task_introduction}`},
      {text: "\n\n"}
    ]
  }
  if(isTaskFinished) taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task_finished"})
  else{
    taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task.requirements"})
    if(requirements.get_all_items){
      taskBody.rawtext.push({text: "\n"})
      taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task.requirements.all_items"})
      for(let i=0;i<requirements.get_all_items.length;i++){
        taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task.requirements.all_items_display",with:{rawtext:[{translate:`item.${requirements.get_all_items[i].item_id}`},{text:`${requirements.get_all_items[i].count.toString()}`}]}})
      }
    }
    if(requirements.get_any_items){
      taskBody.rawtext.push({text: "\n"})
      taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task.requirements.any_items"})
      for(let i=0;i<requirements.get_any_items.length;i++){
        taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task.requirements.any_items_display",with:{rawtext:[{translate:`item.${requirements.get_any_items[i].item_id}`},{text:`${requirements.get_any_items[i].count.toString()}`}]}})
      }
    }
    if(requirements.get_all_tag_items){
      taskBody.rawtext.push({text: "\n"})
      taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task.requirements.all_tag_items"})
      for(let i=0;i<requirements.get_all_tag_items.length;i++){
        taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task.requirements.all_tag_items_display",with:{rawtext:[{translate:`tag.${requirements.get_all_tag_items[i].tag_id}`},{text:`${requirements.get_all_tag_items[i].count.toString()}`}]}})
      }
    }
    if(requirements.get_any_tag_items){
      taskBody.rawtext.push({text: "\n"})
      taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task.requirements.any_tag_items"})
      for(let i=0;i<requirements.get_any_tag_items.length;i++){
        taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task.requirements.any_tag_items_display",with:{rawtext:[{translate:`tag.${requirements.get_any_tag_items[i].tag_id}`},{text:`${requirements.get_any_tag_items[i].count.toString()}`}]}})
      }
    }
  };
  if(isAwardClaimed) taskBody.rawtext.push({text: "\n"},{translate: "ring_in_good_fortune.text.award_claimed"})
  else{
    taskBody.rawtext.push({text: "\n"},{translate: "ring_in_good_fortune.text.task.award"},{text: "\n"})
    if(award.get_items){
      for(let i=0;i<award.get_items.length;i++){
        taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task.award.items_display",with:{rawtext:[{translate:`item.${award.get_items[i].item_id}`},{text:`${award.get_items[i].count.toString()}`}]}})
      }
    }
    if(award.add_xp){
      taskBody.rawtext.push({translate: "ring_in_good_fortune.text.task.award.add_xp",with:{rawtext:[{text:`${award.add_xp.toString()}`}]}})
    }
  };
  taskPage.body(taskBody);
  taskPage.button1("%ring_in_good_fortune.text.ruturn_to_tasks_chapter");
  if(isTaskFinished&&isAwardClaimed){
    taskPage.button2("%ring_in_good_fortune.text.task_finished_button");
  }
  else if(isTaskFinished&&!isAwardClaimed){
    taskPage.button2("%ring_in_good_fortune.text.claim_award_button");
  }
  else taskPage.button2("%ring_in_good_fortune.text.submit_task");
  taskPage.show(player).then((response)=>{
    if (response.canceled) return;
    if(isTaskFinished&&isAwardClaimed||response.selection==0){
      showChapterTaskList(chapter,player);
    }
    else if(isTaskFinished&&!isAwardClaimed){
      giveAward(player,task);
      showChapterTaskList(chapter,player);
    }
    else{
      let event=checkTasks(task,player,true);
      if(event) showChapterTaskList(chapter,player);
    }
  })
}

function checkTasks(task,player,autoClaimAward){
  const inventory=player.getComponent("minecraft:inventory").container;
  const requirements=task.requirement;
  const taskId=task.task_id;
  const taskName=task.task_name;
  const playerName=player.name;
  let meet_all_items=false;
  let meet_any_items=false;
  let meet_all_tag_items=false;
  let meet_any_tag_items=false;
  if(requirements.get_all_items){
    let meet_requirements_all_item=[]
    for(let i=0;i<requirements.get_all_items.length;i++){
      let require_item=requirements.get_all_items[i].item_id;
      let require_amount=requirements.get_all_items[i].count;
      let amount=0;
      for(let i=0;i<inventory.size;i++){
        let itemInSlot=inventory.getItem(i);
        if(itemInSlot!==undefined&&itemInSlot.typeId==require_item) amount+=itemInSlot.amount;
      }
      if(amount>=require_amount) meet_requirements_all_item.push(require_item);
    }
    if(meet_requirements_all_item.length==requirements.get_all_items.length) meet_all_items=true;
  }
  else meet_all_items=true;
  if(requirements.get_any_items){
    let meet_requirements_any_item=[]
    for(let i=0;i<requirements.get_any_items.length;i++){
      let require_item=requirements.get_any_items[i].item_id;
      let require_amount=requirements.get_any_items[i].count;
      let amount=0;
      for(let i=0;i<inventory.size;i++){
        let itemInSlot=inventory.getItem(i);
        if(itemInSlot!==undefined&&itemInSlot.typeId==require_item) amount+=itemInSlot.amount;
      }
      if(amount>=require_amount) meet_requirements_any_item.push(require_item);
    }
    if(meet_requirements_any_item.length>0) meet_any_items=true;
  }
  else meet_any_items=true;
  if(requirements.get_all_tag_items){
    let meet_requirements_tag_item=[]
    for(let i=0;i<requirements.get_all_tag_items.length;i++){
      let require_tag=requirements.get_all_tag_items[i].tag_id;
      let require_amount=requirements.get_all_tag_items[i].count;
      let amount=0;
      for(let i=0;i<inventory.size;i++){
        let itemInSlot=inventory.getItem(i);
        if(itemInSlot!==undefined&&itemInSlot.hasTag(require_tag)) amount+=itemInSlot.amount;
      }
      if(amount>=require_amount) meet_requirements_tag_item.push(require_tag);
    }
    if(meet_requirements_tag_item.length==requirements.get_all_tag_items.length) meet_all_tag_items=true;
  }
  else meet_all_tag_items=true;
  if(requirements.get_any_tag_items){
    let meet_requirements_any_tag_item=[]
    for(let i=0;i<requirements.get_any_tag_items.length;i++){
      let require_tag=requirements.get_any_tag_items[i].tag_id;
      let require_amount=requirements.get_any_tag_items[i].count;
      let amount=0;
      for(let i=0;i<inventory.size;i++){
        let itemInSlot=inventory.getItem(i);
        if(itemInSlot!==undefined&&itemInSlot.hasTag(require_tag)) amount+=itemInSlot.amount;
      }
      if(amount>=require_amount) meet_requirements_any_tag_item.push(require_tag);
    }
    if(meet_requirements_any_tag_item.length>0) meet_any_tag_items=true;
  }
  else meet_any_tag_items=true;
  if(meet_any_items&&meet_all_items&&meet_all_tag_items&&meet_any_tag_items){
    player.addTag(`ring_in_good_fortune:completed_task.${taskId}`)
    if(autoClaimAward) giveAward(player,task);
    world.sendMessage({rawtext:[{translate:"ring_in_good_fortune.text.finish_task_broadcast",with:{rawtext:[{text:`${playerName}`},{translate:taskName}]}}]})
    return true;
  }
  else{
    player.sendMessage("%ring_in_good_fortune.text.unfinish_task");
    return false;
  }
}

function giveAward(player,task){
  const inventory=player.getComponent("minecraft:inventory").container;
  const award=task.award;
  const taskId=task.task_id;
  player.addTag(`ring_in_good_fortune:claimed_award.${taskId}`)
  if(award.get_items){
    for(let i=0;i<award.get_items.length;i++){
      let typeId=award.get_items[i].item_id;
      let count=award.get_items[i].count;
      giveItem(player,typeId,count)
    }
  }
  if(award.add_xp){
    let xp=award.add_xp;
    player.addExperience(xp)
  }
  if(award.give_tag){
    player.addTag(award.give_tag)
  }
}